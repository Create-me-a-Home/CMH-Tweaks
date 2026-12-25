package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.TclayerGroupInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** TCLayer: the same slot group name filter, with its pattern compiled once (see {@link TclayerGroupInfo}). */
@Pseudo
@Mixin(targets = "dev.emi.trinkets.compat.WrappingTrinketsUtils", remap = false)
public abstract class TclayerGroupInfoMixin {
    @Inject(method = "filterGroupInfo", at = @At("HEAD"), cancellable = true)
    private static void cmh$compiledOnce(String name, CallbackInfoReturnable<String> cir) {
        if (TclayerGroupInfo.enabled()) cir.setReturnValue(TclayerGroupInfo.filter(name));
    }
}
