package dev.cmh.tweaks.mixin;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gliders (vc_gliders) asks isGlidingWithActiveGlider for every random block display tick around the player
 * (updraft particles). The method searches the Curios/Trinkets/Accessories slots before checking onGround and
 * isTouchingWater, which make it return false anyway: answer those two first.
 */
@Mixin(targets = "net.venturecraft.gliders.util.GliderUtil", remap = false)
public class GliderUtilMixin {
    @Inject(method = "isGlidingWithActiveGlider", at = @At("HEAD"), cancellable = true)
    private static void cmh$cheapChecksFirst(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity.isOnGround() || entity.isTouchingWater()) cir.setReturnValue(false);
    }
}
