package dev.cmh.tweaks;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Util;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Keeps a copy of the last loading-screen frame and draws it over the world while {@link EntryFade} runs. */
public final class EntryFadeFrame {
    public static final EntryFade FADE = new EntryFade();
    private static final Logger LOGGER = LoggerFactory.getLogger("CMH Tweaks");
    private static SimpleFramebuffer frame;
    private static MethodHandle emiLoaded;
    private static boolean emiAbsent;

    private EntryFadeFrame() {}

    /**
     * Sodium's isTerrainRenderComplete means its build queue is empty; the chunks around the player must also have
     * arrived, or an empty queue only says nothing came in yet.
     */
    public static boolean terrainReady(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        ClientWorld world = client.world;
        if (player == null || world == null) {
            return true;
        }
        if (!client.worldRenderer.isTerrainRenderComplete()) {
            return false;
        }
        int radius = EntryFade.waitRadius(client.options.getClampedViewDistance());
        ChunkPos center = player.getChunkPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (!world.getChunkManager().isChunkLoaded(center.x + dx, center.z + dz)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * With holdUntilEmiLoaded, the terrain screen also waits for EMI's reload, so its garbage collections happen
     * behind the loading screen rather than in the world. Off by default; true when EMI is absent or has changed.
     */
    public static boolean emiReady() {
        if (!TweaksConfig.get().holdUntilEmiLoaded() || emiAbsent) {
            return true;
        }
        try {
            if (emiLoaded == null) {
                // shortcut: EmiReloadManager is EMI's runtime class, not its API; recheck isLoaded() on EMI updates
                emiLoaded = MethodHandles.publicLookup().findStatic(Class.forName("dev.emi.emi.runtime.EmiReloadManager"),
                        "isLoaded", MethodType.methodType(boolean.class));
            }
            return (boolean) emiLoaded.invokeExact();
        } catch (Throwable e) {
            emiAbsent = true;
            if (FabricLoader.getInstance().isModLoaded("emi")) {
                LOGGER.warn("EMI changed: the terrain screen no longer waits for it", e);
            }
            return true;
        }
    }

    /** Called from a client tick: ticks run before the next frame, so the main framebuffer still holds the loading screen. */
    public static void capture(MinecraftClient client) {
        if (!RenderSystem.isOnRenderThread()) {
            FADE.stop();
            return;
        }
        int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
        close();
        Framebuffer main = client.getFramebuffer();
        int width = main.textureWidth;
        int height = main.textureHeight;
        try {
            frame = new SimpleFramebuffer(width, height, false, MinecraftClient.IS_SYSTEM_MAC);
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.fbo);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, frame.fbo);
            GlStateManager._glBlitFrameBuffer(0, 0, width, height, 0, 0, width, height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
            // the main framebuffer's alpha is not meaningful (vanilla ignores it on screen): make the copy opaque
            GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, frame.fbo);
            GlStateManager._colorMask(false, false, false, true);
            GlStateManager._clearColor(0f, 0f, 0f, 1f);
            GlStateManager._clear(GL11.GL_COLOR_BUFFER_BIT, MinecraftClient.IS_SYSTEM_MAC);
            LOGGER.info("Entry fade started");
        } catch (RuntimeException e) {
            // a framebuffer the driver refuses costs the fade, never the join
            LOGGER.warn("Entry fade skipped", e);
            FADE.stop();
            close();
        } finally {
            GlStateManager._colorMask(true, true, true, true);
            GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);
        }
    }

    /** Called at the end of each frame, after the HUD and screens. */
    public static void draw(MinecraftClient client) {
        if (frame == null) {
            return;
        }
        float alpha = FADE.alpha(Util.getMeasuringTimeMs());
        if (alpha < 0f || client.world == null) {
            FADE.stop();
            close();
            // deleting the copy unbinds every framebuffer: give the rest of the frame the main one back
            client.getFramebuffer().beginWrite(false);
            return;
        }
        Framebuffer main = client.getFramebuffer();
        float width = main.textureWidth;
        float height = main.textureHeight;
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0f, width, height, 0f, -1f, 1f), VertexSorter.BY_Z);
        MatrixStack modelView = RenderSystem.getModelViewStack();
        modelView.push();
        modelView.loadIdentity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexProgram);
        RenderSystem.setShaderTexture(0, frame.getColorAttachment());
        RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
        // framebuffer textures are bottom-up: the top of the screen is v = 1
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        buffer.vertex(0, height, 0).texture(0f, 0f).next();
        buffer.vertex(width, height, 0).texture(1f, 0f).next();
        buffer.vertex(width, 0, 0).texture(1f, 1f).next();
        buffer.vertex(0, 0, 0).texture(0f, 1f).next();
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        modelView.pop();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
    }

    private static void close() {
        if (frame != null) {
            frame.delete();
            frame = null;
        }
    }
}
