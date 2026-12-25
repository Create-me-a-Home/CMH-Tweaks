package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.XaeroIconPack;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resource.ReloadableResourceManagerImpl;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourceType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/**
 * Ember's Atlas: on each client resource reload, Xaero's Minimap icon packs also become Ember's Atlas mob icons
 * (see {@link XaeroIconPack}). Skipped when Ember's Atlas is absent.
 */
@Mixin(ReloadableResourceManagerImpl.class)
public abstract class XaeroIconsForEmbersAtlasMixin {
    @Shadow
    @Final
    private ResourceType type;

    @ModifyVariable(method = "reload", at = @At("HEAD"), argsOnly = true)
    private List<ResourcePack> cmh$xaeroIconsForEmbersAtlas(List<ResourcePack> packs) {
        if (type != ResourceType.CLIENT_RESOURCES || !FabricLoader.getInstance().isModLoaded("embersatlas")) return packs;
        return XaeroIconPack.insertInto(packs);
    }
}
