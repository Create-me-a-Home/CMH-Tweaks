package dev.cmh.tweaks.mixin;

import dev.cmh.tweaks.EntryFadeFrame;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Entry fade: armed on the first world of a connection, started when "Loading terrain" gives way to it. */
@Mixin(MinecraftClient.class)
public abstract class EntryFadeClientMixin {
    @Shadow public ClientWorld world;
    @Shadow public Screen currentScreen;

    @Inject(method = "joinWorld", at = @At("HEAD"))
    private void cmh$armEntryFade(ClientWorld newWorld, CallbackInfo ci) {
        EntryFadeFrame.FADE.onJoinWorld(this.world == null, FabricLoader.getInstance().isModLoaded("smoothloadingscreen"));
    }

    @Inject(method = "setScreen", at = @At("HEAD"))
    private void cmh$startEntryFade(Screen screen, CallbackInfo ci) {
        if (EntryFadeFrame.FADE.onScreenChange(this.currentScreen instanceof DownloadingTerrainScreen,
                screen == null && this.world != null, Util.getMeasuringTimeMs())) {
            EntryFadeFrame.capture((MinecraftClient) (Object) this);
        }
    }
}
