package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.KeybindAtlasLayout;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keybind Atlas layout detection, once the window (and so GLFW) exists and every mod has started. */
@Mixin(MinecraftClient.class)
public abstract class KeybindAtlasLayoutMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void cmh$detectKeyboardLayout(CallbackInfo ci) {
        KeybindAtlasLayout.detectOnce();
    }
}
