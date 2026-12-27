package dev.cmh.tweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cmh.tweaks.TipsTopLeft;
import net.darkhax.tipsmod.api.resources.ITip;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Tips 12.1: the screen height its tip is placed from, so that the tip starts at the top left (see {@link TipsTopLeft}).
 * The lines are counted with the same wrap width Tips uses.
 */
@Pseudo
@Mixin(targets = "net.darkhax.tipsmod.impl.client.TipRenderHandler", remap = false)
public abstract class TipsTopLeftMixin {
    @Shadow
    private static ITip tip;

    // ordinal 1: the second int local, textWidth (the first is currentCycleTime) in Tips 12.1.9
    @ModifyExpressionValue(method = "drawTip",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screen/Screen;height:I", remap = true))
    private static int cmh$topLeft(int screenHeight, @Local(ordinal = 1) int textWidth) {
        if (!TipsTopLeft.enabled()) return screenHeight;
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        return TipsTopLeft.screenHeight(font.wrapLines(tip.getText(), textWidth).size(),
                font.wrapLines(tip.getTitle(), textWidth).size());
    }
}
