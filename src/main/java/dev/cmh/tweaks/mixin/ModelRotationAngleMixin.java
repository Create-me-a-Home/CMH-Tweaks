package dev.cmh.tweaks.mixin;

import com.google.gson.JsonObject;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Minecraft 1.20.1 rejects block and item model elements rotated by anything but 0, 22.5 or 45 degrees, so
 * resource packs made for newer versions (which accept any angle from -45 to 45) lose those models.
 * The rotation itself already works for any angle; only the check is lifted. The rescale factor stays
 * vanilla's, which is only right for 22.5 and 45 degrees.
 */
@Mixin(targets = "net.minecraft.client.render.model.json.ModelElement$Deserializer")
public class ModelRotationAngleMixin {
    @Inject(method = "deserializeRotationAngle", at = @At("HEAD"), cancellable = true)
    private void cmh$anyAngle(JsonObject json, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(MathHelper.clamp(JsonHelper.getFloat(json, "angle"), -45.0f, 45.0f));
    }
}
