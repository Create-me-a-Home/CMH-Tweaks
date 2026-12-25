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

    public static void remember(Object state, boolean whole) {
        WHOLE.put(state, whole);
    }

    public static void onModelsReloaded() {
        WHOLE.clear();
    }
}
