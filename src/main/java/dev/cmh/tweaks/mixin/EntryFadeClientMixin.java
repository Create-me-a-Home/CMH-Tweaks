package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.AccessoriesSlotCache;
import dev.cmh.tweaks.EntryFadeFrame;
import dev.cmh.tweaks.FoliageBudget;
import dev.cmh.tweaks.PanoramaAlign;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Entry fade: armed on the first world of a connection. "Loading terrain" stays until the terrain around the player
 * is built (at most 15 s more), the panorama turns to the player's view, then the last image fades into the world.
 * Every join and the close of its terrain screen also bound the Interactive Foliage budget window.
 */
@Mixin(MinecraftClient.class)
public abstract class EntryFadeClientMixin {
    @Unique private static final Logger CMH_LOGGER = LoggerFactory.getLogger("CMH Tweaks");

    @Shadow public ClientWorld world;
    @Shadow public Screen currentScreen;

    @Inject(method = "joinWorld", at = @At("HEAD"))
    private void cmh$armEntryFade(ClientWorld newWorld, CallbackInfo ci) {
        EntryFadeFrame.FADE.onJoinWorld(this.world == null, FabricLoader.getInstance().isModLoaded("smoothloadingscreen"));
        FoliageBudget.JOIN.onJoinWorld(Util.getMeasuringTimeMs());
        AccessoriesSlotCache.onTagsChanged();
    }

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screen/Screen;)V", at = @At("HEAD"))
    private void cmh$clearEntryFade(Screen screen, CallbackInfo ci) {
        EntryFadeFrame.FADE.onDisconnect();
        FoliageBudget.JOIN.onDisconnect();
    }

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void cmh$startEntryFade(Screen screen, CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        boolean fromTerrainScreen = this.currentScreen instanceof DownloadingTerrainScreen;
        boolean toWorld = screen == null && this.world != null;
        long now = Util.getMeasuringTimeMs();
        // only the close into the world waits: any other screen (server resource pack, disconnect...) goes through
        if (fromTerrainScreen && toWorld && EntryFadeFrame.FADE.isArmed()) {
            if (EntryFadeFrame.FADE.holdTerrainScreen(EntryFadeFrame.terrainReady(client) && EntryFadeFrame.emiReady(), now)
                    || EntryFadeFrame.FADE.aligning(PanoramaAlign.targetSpin(client), now)) {
                ci.cancel();
                return;
            }
            CMH_LOGGER.info("Entry fade: terrain screen kept {} ms more, {}", EntryFadeFrame.FADE.holdMs(now),
                    Float.isNaN(EntryFadeFrame.FADE.alignTarget()) ? "no panorama turn (another world)"
                            : "panorama turned to the player");
        }
        if (fromTerrainScreen) {
            FoliageBudget.JOIN.onTerrainScreenClosed(now);
        }
        if (EntryFadeFrame.FADE.onScreenChange(fromTerrainScreen, toWorld, now)) {
            EntryFadeFrame.capture(client);
        }
    }
}
