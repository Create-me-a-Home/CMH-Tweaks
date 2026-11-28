package dev.cmh.tweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resource.ResourcePackManager;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * With Tips installed, Aether enables or disables its builtin/aether_tips pack at startup and then always asks
 * for a full resource reload once loading is done (refreshPacks), even when the pack list did not change.
 * Only ask for it when enable/disable actually changed something.
 */
@Mixin(targets = "com.aetherteam.aether.client.AetherClient", remap = false)
public class AetherClientMixin {
    @Unique
    private static boolean cmh$packsChanged;

    @WrapOperation(method = "autoApplyPacks", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/class_3283;method_49427(Ljava/lang/String;)Z"),
            @At(value = "INVOKE", target = "Lnet/minecraft/class_3283;method_49428(Ljava/lang/String;)Z")})
    private static boolean cmh$recordChange(ResourcePackManager packs, String id, Operation<Boolean> original) {
        boolean changed = original.call(packs, id);
        cmh$packsChanged |= changed;
        return changed;
    }

    @WrapOperation(method = "autoApplyPacks", at = @At(value = "FIELD",
            target = "Lcom/aetherteam/aether/client/AetherClient;refreshPacks:Z", opcode = Opcodes.PUTSTATIC))
    private static void cmh$refreshOnlyIfChanged(boolean value, Operation<Void> original) {
        original.call(value && cmh$packsChanged);
    }
}
