package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.GlassShapes;
import net.minecraft.client.render.model.BakedModelManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** New models (F3+T, resource pack change) can change the block shapes MoreCulling gives: forget the kept ones. */
@Mixin(BakedModelManager.class)
public abstract class ModelReloadMixin {
    @Inject(method = "upload", at = @At("TAIL"))
    private void cmh$forgetGlassShapes(CallbackInfo ci) {
        GlassShapes.onModelsReloaded();
    }
}
