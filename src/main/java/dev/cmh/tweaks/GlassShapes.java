package dev.cmh.tweaks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Weather Glass asks whether the default state of every modded block is a full cube, on the title screen and again
 * after each join. With MoreCulling the shape comes from the block's model, so each answer made ModernFix prepare
 * that model: up to 30 s of freeze after a join. The answers are kept per block state until the models reload.
 */
public final class GlassShapes {
    private static final Map<Object, Boolean> WHOLE = new ConcurrentHashMap<>();

    private GlassShapes() {
    }

    /** The answer kept for this block state, or null when Weather Glass must work it out. */
    public static Boolean whole(Object state) {
        return WHOLE.get(state);
    }

    public static void remember(Object state, boolean whole) {
        WHOLE.put(state, whole);
    }

    public static void onModelsReloaded() {
        WHOLE.clear();
    }
}
