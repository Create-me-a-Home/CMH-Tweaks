package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.FoliageBudget;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Compatibility and performance with Interactive Foliage 2.3: lowers the upper bound of its per-frame budget after a
 * join (see {@link FoliageBudget}). When the method or the constant changes, nothing is applied.
 */
@Pseudo
@Mixin(targets = "net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer", remap = false)
public abstract class InteractiveFoliageBudgetMixin {
    @ModifyConstant(method = "measureFrame", constant = @Constant(longValue = 16_000_000L))
    private static long cmh$joinBudget(long modMaxNanos) {
        return FoliageBudget.enabled() ? FoliageBudget.JOIN.maxBudget(modMaxNanos, Util.getMeasuringTimeMs()) : modMaxNanos;
    }
}
