package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.EntryFade;
import dev.cmh.tweaks.EntryFadeFrame;
import net.minecraft.client.gui.RotatingCubeMapRenderer;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Entry fade: while the terrain screen waits, the panorama turns to the player's view, the short way round. */
@Mixin(RotatingCubeMapRenderer.class)
public abstract class PanoramaAlignMixin {
    // Yarn names the spin "pitch": the yaw angle of the panorama, in degrees
    @Shadow private float pitch;
    @Unique private float cmh$alignFrom = Float.NaN;

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float cmh$turnToPlayer(float delta) {
        float t = EntryFadeFrame.FADE.alignProgress(Util.getMeasuringTimeMs());
        if (t < 0f) {
            this.cmh$alignFrom = Float.NaN;
            return delta;
        }
        if (Float.isNaN(this.cmh$alignFrom)) {
            this.cmh$alignFrom = this.pitch;
        }
        this.pitch = EntryFade.lerpAngle(this.cmh$alignFrom, EntryFadeFrame.FADE.alignTarget(), t);
        // no spin of its own while turning
        return 0f;
    }
}
