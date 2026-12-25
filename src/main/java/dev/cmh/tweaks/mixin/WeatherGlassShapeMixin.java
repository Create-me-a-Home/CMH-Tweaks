package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.GlassShapes;
import dev.cmh.tweaks.TweaksConfig;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Weather Glass: its full-cube answers are kept per block state (see {@link GlassShapes}). */
@Pseudo
@Mixin(targets = "com.duffopuffo.weatherglass.client.GlassBlocks", remap = false)
public abstract class WeatherGlassShapeMixin {
    @Inject(method = "whole", at = @At("HEAD"), cancellable = true)
    private static void cmh$knownShape(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        Boolean whole = TweaksConfig.get().weatherGlassShapeCache() ? GlassShapes.whole(state) : null;
        if (whole != null) cir.setReturnValue(whole);
    }

    @Inject(method = "whole", at = @At("RETURN"))
    private static void cmh$rememberShape(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (TweaksConfig.get().weatherGlassShapeCache()) GlassShapes.remember(state, cir.getReturnValueZ());
    }
}
