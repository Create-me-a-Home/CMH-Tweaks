package dev.cmh.tweaks.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.venturecraft.gliders.util.VCGliderTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gliders runs updraftParticles on every random block display tick around the player, and asks whether the player
 * glides (two searches of the Curios/Trinkets/Accessories slots) before checking that the block makes updrafts at
 * all (fire, magma, campfires). In the air, GliderUtilMixin's shortcut does not apply, and the searches cost about
 * 4 % of the render thread. Check the block tag first: the same particles, without the searches for other blocks.
 */
@Mixin(targets = "net.venturecraft.gliders.util.ClientUtil", remap = false)
public class GliderUpdraftParticlesMixin {
    @Inject(method = "updraftParticles", at = @At("HEAD"), cancellable = true)
    private static void cmh$updraftBlocksOnly(BlockState state, World world, BlockPos pos, Random random, CallbackInfo ci) {
        if (!state.isIn(VCGliderTags.UPDRAFT_BLOCKS)) ci.cancel();
    }
}
