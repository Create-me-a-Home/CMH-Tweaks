package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.SlashCommandKey;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lists the second command key with the others, so options.txt saves it and the controls screen shows it. */
@Mixin(GameOptions.class)
public abstract class SlashCommandOptionsMixin {
    @Mutable @Shadow @Final public KeyBinding[] allKeys;

    @Inject(method = "load", at = @At("HEAD"))
    private void cmh$addSlashCommandKey(CallbackInfo ci) {
        if (!ArrayUtils.contains(this.allKeys, SlashCommandKey.KEY)) {
            this.allKeys = ArrayUtils.add(this.allKeys, SlashCommandKey.KEY);
        }
    }
}
