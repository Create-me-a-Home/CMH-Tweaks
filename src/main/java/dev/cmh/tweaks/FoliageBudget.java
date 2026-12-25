package dev.cmh.tweaks;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

/**
 * Interactive Foliage gives its foliage work a quarter of each frame, from 4 to 16 ms: right after a join, when the
 * chunks arrive and frames are slow, that grows to 16 ms and keeps frames slow. From the join until 30 s after the
 * entry fade, its upper bound is held at its own 4 ms minimum. Only a number of the mod changes; nothing is copied.
 */
public final class FoliageBudget {
    public static final FoliageBudget JOIN = new FoliageBudget();
    public static final long CAP_NANOS = 4_000_000L;
    /** The 1 s fade, then 30 s. */
    static final long AFTER_TERRAIN_SCREEN_MS = 31_000L;

    private long joinMs = -1;
    private long closedMs = -1;

    public static boolean supports(String version) {
        return version.startsWith("2.3.");
    }

    /** Config switch on, and the Interactive Foliage version this was read from. */
    public static boolean enabled() {
        return Enabled.VALUE;
    }

    public void onJoinWorld(long nowMs) {
        joinMs = nowMs;
        closedMs = -1;
    }

    public void onTerrainScreenClosed(long nowMs) {
        closedMs = nowMs;
    }

    public void onDisconnect() {
        joinMs = -1;
        closedMs = -1;
    }

    public long maxBudget(long modMaxNanos, long nowMs) {
        boolean active = joinMs >= 0 && (closedMs < 0 || nowMs - closedMs < AFTER_TERRAIN_SCREEN_MS);
        return active ? Math.min(modMaxNanos, CAP_NANOS) : modMaxNanos;
    }

    private static final class Enabled {
        static final boolean VALUE = compute();

        private static boolean compute() {
            if (!TweaksConfig.get().foliageJoinBudget()) return false;
            String version = FabricLoader.getInstance().getModContainer("mc2_interactivefoliage")
                    .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("");
            if (supports(version)) return true;
            LoggerFactory.getLogger("CMH Tweaks").warn("Interactive Foliage {} is not 2.3: its join budget is left alone", version);
            return false;
        }
    }
}
