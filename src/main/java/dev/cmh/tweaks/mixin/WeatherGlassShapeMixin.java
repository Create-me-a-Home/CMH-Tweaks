package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.GlassShapes;
import dev.cmh.tweaks.TweaksConfig;
import net.minecraft.block.BlockState;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/** Weather Glass: its full-cube answers are kept per block state (see {@link GlassShapes}), and each scan is logged. */
@Pseudo
@Mixin(targets = "com.duffopuffo.weatherglass.client.GlassBlocks", remap = false)
public abstract class WeatherGlassShapeMixin {
    /** Empty while weatherGlassShapeCache is off, as nothing is remembered then. */
    @Inject(method = "whole", at = @At("HEAD"), cancellable = true)
    private static void cmh$knownShape(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        Boolean whole = GlassShapes.whole(state);
        if (whole != null) cir.setReturnValue(whole);
    }

    @Inject(method = "whole", at = @At("RETURN"))
    private static void cmh$rememberShape(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (TweaksConfig.get().weatherGlassShapeCache()) GlassShapes.remember(state, cir.getReturnValueZ());
    }

    @Inject(method = "modsWithGlass", at = @At("HEAD"))
    private static void cmh$scanStarted(CallbackInfoReturnable<Map<String, Integer>> cir) {
        GlassShapes.scanStarted();
    }

    @Inject(method = "modsWithGlass", at = @At("RETURN"))
    private static void cmh$scanDone(CallbackInfoReturnable<Map<String, Integer>> cir) {
        LoggerFactory.getLogger("CMH Tweaks").info(GlassShapes.scanDone(cir.getReturnValue()));
    }
}
