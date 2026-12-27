package dev.cmh.tweaks.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Biome Particle Weather 5.2.4 invokes client particle creation from server lightning ticks. */
@Pseudo
@Mixin(targets = "org.shadowmaster435.biomeparticleweather.util.StaticMethods", remap = false)
public abstract class BiomeParticleWeatherLightningMixin {
    @Inject(method = "spawn_particles", at = @At("HEAD"), cancellable = true, require = 0)
    private static void cmh$skipServerParticles(Entity entity, CallbackInfo ci) {
        if (!entity.getWorld().isClient()) {
            ci.cancel();
        }
    }
}
