package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.CreateStationMarkers;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Create and Ember's Atlas: keeps the Create station markers up to date (see {@link CreateStationMarkers}). */
@Mixin(MinecraftClient.class)
public abstract class CreateStationMarkersMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void cmh$createStationMarkers(CallbackInfo ci) {
        CreateStationMarkers.tick((MinecraftClient) (Object) this);
    }
}
