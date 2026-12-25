package dev.cmh.tweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cmh.tweaks.AccessoriesSlotCache;
import io.wispforest.accessories.api.slot.SlotType;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Accessories: the answer of its slot tag validator is kept per item and slot (see {@link AccessoriesSlotCache}).
 * The lambda name is only valid for 1.0.0-beta.49, which {@link AccessoriesSlotCache#enabled()} checks.
 */
@Pseudo
@Mixin(targets = "io.wispforest.accessories.api.AccessoriesAPI", remap = false)
public abstract class AccessoriesSlotCacheMixin {
    @WrapMethod(method = "lambda$static$4(Lnet/minecraft/class_1937;Lio/wispforest/accessories/api/slot/SlotType;ILnet/minecraft/class_1799;)Lnet/fabricmc/fabric/api/util/TriState;")
    private static TriState cmh$slotAnswer(World world, SlotType slot, int index, ItemStack stack, Operation<TriState> original) {
        if (!AccessoriesSlotCache.enabled()) {
            return original.call(world, slot, index, stack);
        }
        Item item = stack.getItem();
        Object known = AccessoriesSlotCache.known(item, slot.name());
        if (known != null) {
            return (TriState) known;
        }
        int generation = AccessoriesSlotCache.generation();
        TriState answer = original.call(world, slot, index, stack);
        AccessoriesSlotCache.remember(item, slot.name(), answer, generation);
        return answer;
    }
}
