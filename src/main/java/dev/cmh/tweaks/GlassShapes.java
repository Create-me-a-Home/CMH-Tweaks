package dev.cmh.tweaks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Weather Glass asks whether the default state of every modded block is a full cube, while the resources load and
 * again after each join. The answer comes from the collision shape, but asking for it after a join makes ModernFix
 * rebuild the block's whole shape cache, where MoreCulling asks for the model: up to 30 s of freeze. The models and
 * resource packs do not change the answer, so it is kept per block state for the whole session.
 */
public final class GlassShapes {
    // shortcut: a mod that changes its collision shapes without a restart (datapack /reload, config reloaded in game)
    // keeps the old answer until the game restarts; weatherGlassShapeCache=false is the way out
    private static final Map<Object, Boolean> WHOLE = new ConcurrentHashMap<>();
    private static int asked;
    private static int kept;
    private static long scanStartNanos;

    private GlassShapes() {
    }

    /** The answer kept for this block state, or null when Weather Glass must work it out. */
    public static Boolean whole(Object state) {
        Boolean whole = WHOLE.get(state);
        asked++;
        if (whole != null) kept++;
        return whole;
    }

    public static void remember(Object state, boolean whole) {
        WHOLE.put(state, whole);
    }

    public static void scanStarted() {
        asked = 0;
        kept = 0;
        scanStartNanos = System.nanoTime();
    }

    /** One log line per Weather Glass scan: its own result, to compare runs, and what the kept answers saved. */
    public static String scanDone(Map<String, Integer> glassByMod) {
        int glass = glassByMod.values().stream().mapToInt(Integer::intValue).sum();
        return "Weather Glass scan: " + glass + " glass blocks in " + glassByMod.size() + " mods, " + asked
                + " shapes asked (" + kept + " kept), " + (System.nanoTime() - scanStartNanos) / 1_000_000L + " ms";
    }
}
