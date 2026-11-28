package dev.cmh.tweaks.mixin;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stellarity replaces leather_layer_1/2.png with a strip of five armours (320x32) that only its core shader can
 * cut, so with Iris shaders every leather armour is stretched. Stellarity fixes that with OptiFine CIT rules
 * (assets/minecraft/optifine/cit/*_armor), which the pack can no longer read since CIT Resewn was removed.
 * Apply the same four rules here, with the textures Stellarity already ships.
 */
@Mixin(ArmorFeatureRenderer.class)
public class StellarityLeatherArmorMixin {
    @Unique
    private static final boolean CMH$STELLARITY = FabricLoader.getInstance().isModLoaded("mr_stellarity");
    @Unique
    private static final Map<String, Identifier> CMH$TEXTURES = new HashMap<>();
    @Unique
    private static ItemStack cmh$stack = ItemStack.EMPTY;

    @Inject(method = "renderArmor", at = @At("HEAD"))
    private void cmh$rememberStack(MatrixStack matrices, VertexConsumerProvider buffers, LivingEntity entity,
                                   EquipmentSlot slot, int light, BipedEntityModel<?> model, CallbackInfo ci) {
        cmh$stack = entity.getEquippedStack(slot);
    }

    @Inject(method = "getArmorTexture", at = @At("RETURN"), cancellable = true)
    private void cmh$stellarityTexture(ArmorItem item, boolean secondLayer, @Nullable String overlay,
                                       CallbackInfoReturnable<Identifier> cir) {
        if (!CMH$STELLARITY || cmh$stack.getItem() != item
                || !cir.getReturnValue().getPath().startsWith("textures/models/armor/leather_layer_")) return;
        NbtCompound nbt = cmh$stack.getNbt();
        int cmd = nbt != null && nbt.contains("CustomModelData", NbtElement.NUMBER_TYPE) ? nbt.getInt("CustomModelData") : -1;
        // Stellarity's own rule says 90003 for shulker armour, but its loot tables give 90002.
        String set = switch (cmd) {
            case -1 -> "leather_armor";
            case 90000 -> "ancient_armor";
            case 90001 -> "hallowed_armor";
            case 90002 -> "shulker_armor";
            default -> null;
        };
        if (set == null) return;
        int layer = secondLayer ? 2 : 1;
        // Plain leather: plain 64x32 layers. Stellarity armours: no dyed base, their own texture as the overlay.
        String file = set.equals("leather_armor") ? (overlay != null ? "overlay_" : "layer_") + layer
                : overlay != null ? "layer_" + layer : "empty";
        cir.setReturnValue(CMH$TEXTURES.computeIfAbsent(set + "/" + file,
                k -> new Identifier("minecraft", "optifine/cit/" + k + ".png")));
    }
}
