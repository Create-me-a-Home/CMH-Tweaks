package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.KeybindAtlasCategoryNames;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keybind Atlas 3.0.0: writes the language key of a category, not its translation, when it saves its settings. */
@Pseudo
@Mixin(targets = "com.example.keybindatlas.KeybindAtlasClientConfig", remap = false)
public abstract class KeybindAtlasCategorySaveMixin {
    @Inject(method = "encodeCustomCategory", at = @At("HEAD"))
    private static void cmh$saveKey(CallbackInfoReturnable<String> cir) {
        KeybindAtlasCategoryNames.saving(true);
    }

    @Inject(method = "encodeCustomCategory", at = @At("RETURN"))
    private static void cmh$saveKeyDone(CallbackInfoReturnable<String> cir) {
        KeybindAtlasCategoryNames.saving(false);
    }
}
