package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.SlashCommandKey;
import net.minecraft.client.MinecraftClient;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Opens the command line on the second command key, where vanilla reads its own (only with no screen or overlay). */
@Mixin(MinecraftClient.class)
public abstract class SlashCommandClientMixin {
    @Shadow protected abstract void openChatScreen(String text);

    @Inject(method = "handleInputEvents", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
            target = "Lnet/minecraft/client/option/GameOptions;commandKey:Lnet/minecraft/client/option/KeyBinding;"))
    private void cmh$openCommandOnSecondKey(CallbackInfo ci) {
        if (SlashCommandKey.KEY.wasPressed()) {
            this.openChatScreen("/");
        }
    }
}
