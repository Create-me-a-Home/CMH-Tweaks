package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.EntryFadeFrame;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Entry fade: draws the frozen loading frame over the world, the HUD and screens. */
@Mixin(GameRenderer.class)
public abstract class EntryFadeRendererMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void cmh$drawEntryFade(float tickDelta, long startTime, boolean tick, CallbackInfo ci) {
        EntryFadeFrame.draw(MinecraftClient.getInstance());
    }
}
