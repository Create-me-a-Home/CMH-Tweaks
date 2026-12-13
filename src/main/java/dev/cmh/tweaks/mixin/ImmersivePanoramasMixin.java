package dev.cmh.tweaks.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.ersi.immersivepanoramas.client.FrozenWorldRenderer;

/**
 * Immersive Panoramas backports the 1.21 menu background to 1.20.1: in a world, every screen (inventory, chests...)
 * gets a blur post-effect over the level, which flashes behind the screen with Iris shaders. Keep the vanilla
 * in-world background; the title screen panorama and the capture on disconnect are unchanged.
 */
@Mixin(targets = "xyz.ersi.immersivepanoramas.client.LegacyMenuBackground", remap = false)
public class ImmersivePanoramasMixin {
    @Inject(method = "usesVanillaBackground", at = @At("HEAD"), cancellable = true)
    private static void cmh$vanillaBackgroundInWorld(Screen screen, CallbackInfoReturnable<Boolean> cir) {
        if (MinecraftClient.getInstance().world != null && !FrozenWorldRenderer.isSavingScreen(screen)) {
            cir.setReturnValue(true);
        }
    }
}
