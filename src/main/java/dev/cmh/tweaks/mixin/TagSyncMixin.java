package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.AccessoriesSlotCache;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.SynchronizeTagsS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** New item tags from the server (join, /reload) can change which slots an item fits: forget the kept answers. */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class TagSyncMixin {
    @Inject(method = "onSynchronizeTags", at = @At("TAIL"))
    private void cmh$forgetSlotAnswers(SynchronizeTagsS2CPacket packet, CallbackInfo ci) {
        AccessoriesSlotCache.onTagsChanged();
    }
}
