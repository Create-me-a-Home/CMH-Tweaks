package dev.cmh.tweaks;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.ersi.immersivepanoramas.client.CustomPanoramaManager;

/**
 * Immersive Panoramas captures the panorama from the camera on disconnect; at spin s it shows the captured yaw + s
 * (the rule its own Align View uses). Back in the same world, the spin that faces the player is their yaw minus the
 * captured yaw.
 */
public final class PanoramaAlign {
    private static final Logger LOGGER = LoggerFactory.getLogger("CMH Tweaks");
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("immersivepanoramas");
    private static Field capturedView;
    private static Method worldKey;
    private static Method yaw;
    private static boolean missing;

    private PanoramaAlign() {}

    /** @return the panorama spin facing the player, or NaN when the panorama was not captured in this world. */
    public static float targetSpin(MinecraftClient client) {
        if (!LOADED || missing || client.player == null || !CustomPanoramaManager.hasCustomPanorama()) {
            return Float.NaN;
        }
        try {
            // shortcut: the captured view is private in Immersive Panoramas 1.2, ask its author for an accessor before 1.3
            if (capturedView == null) {
                capturedView = CustomPanoramaManager.class.getDeclaredField("capturedView");
                capturedView.setAccessible(true);
            }
            Object view = capturedView.get(null);
            if (view == null) {
                return Float.NaN;
            }
            if (worldKey == null) {
                worldKey = view.getClass().getDeclaredMethod("worldKey");
                worldKey.setAccessible(true);
                yaw = view.getClass().getDeclaredMethod("yaw");
                yaw.setAccessible(true);
            }
            if (!Objects.equals(worldKey.invoke(view), CustomPanoramaManager.getWorldKey(client))) {
                return Float.NaN;
            }
            return MathHelper.wrapDegrees(client.player.getYaw() - (Float) yaw.invoke(view));
        } catch (ReflectiveOperationException | RuntimeException e) {
            missing = true;
            LOGGER.warn("Immersive Panoramas changed: the entry fade cannot turn its panorama to the player", e);
            return Float.NaN;
        }
    }
}
