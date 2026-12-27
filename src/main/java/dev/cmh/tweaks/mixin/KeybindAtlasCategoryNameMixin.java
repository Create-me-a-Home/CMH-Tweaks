package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.KeybindAtlasCategoryNames;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keybind Atlas 3.0.0: category names that are CMH Tweaks language keys, shown translated. */
@Pseudo
@Mixin(targets = "com.example.keybindatlas.KeyCategory", remap = false)
public abstract class KeybindAtlasCategoryNameMixin {
    @Inject(method = "name", at = @At("RETURN"), cancellable = true)
    private void cmh$translatedName(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(KeybindAtlasCategoryNames.shown(cir.getReturnValue()));
    }
}
