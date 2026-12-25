package dev.cmh.tweaks;

/**
 * When the first "Loading terrain" screen of a connection gives way to the world, its last image fades out over
 * the world. Portals and respawns also open that screen, but only {@code joinWorld} with no world yet arms the fade.
 */
public final class EntryFade {
    public static final long DURATION_MS = 1000L;
    /** Longest the terrain screen is kept past vanilla's own close, so a slow server never leaves the player stuck. */
    public static final long HOLD_MAX_MS = 15000L;
    /** The terrain must stay ready this long: Sodium only queues new sections on the next frame. */
    public static final long READY_STABLE_MS = 500L;

    /** Time the panorama takes to turn to the player's view before the fade. */
    public static final long ALIGN_MS = 1200L;

    private boolean armed;
    private long startMs = -1L;
    private long holdStartMs = -1L;
    private long readySinceMs = -1L;
    private long alignStartMs = -1L;
    private float alignTarget = Float.NaN;

    public void onJoinWorld(boolean firstWorld, boolean slsLoaded) {
        armed = firstWorld && !slsLoaded;
        resetHold();
    }

    /** True from the first join of a connection until its terrain screen gives way. */
    public boolean isArmed() {
        return armed;
    }

    /** Chunks around the player that must be loaded: 3, or fewer when the view distance is shorter. */
    public static int waitRadius(int viewDistance) {
        return Math.max(0, Math.min(3, viewDistance));
    }

    /**
     * Vanilla closes the terrain screen once the player's own section is built, so the rest of the terrain is seen
     * loading. Called each time it asks to close into the world.
     * @return true to keep it open: the terrain is not ready for {@link #READY_STABLE_MS} yet, and
     * {@link #HOLD_MAX_MS} has not run out.
     */
    public boolean holdTerrainScreen(boolean terrainReady, long nowMs) {
        if (!armed) {
            return false;
        }
        if (holdStartMs < 0L) {
            holdStartMs = nowMs;
        }
        if (!terrainReady) {
            readySinceMs = -1L;
        } else if (readySinceMs < 0L) {
            readySinceMs = nowMs;
        }
        boolean ready = readySinceMs >= 0L && nowMs - readySinceMs >= READY_STABLE_MS;
        return !ready && nowMs - holdStartMs < HOLD_MAX_MS;
    }

    /**
     * After the hold, the panorama turns to the player's view, then the fade starts.
     * @param targetSpin the panorama spin facing the player, fixed on the first call; NaN when the panorama is not of
     * this world, which skips the turn
     * @return true while the panorama is turning: keep the terrain screen
     */
    public boolean aligning(float targetSpin, long nowMs) {
        if (!armed) {
            return false;
        }
        if (alignStartMs < 0L) {
            if (Float.isNaN(targetSpin)) {
                return false;
            }
            alignStartMs = nowMs;
            alignTarget = targetSpin;
        }
        return nowMs - alignStartMs < ALIGN_MS;
    }

    public float alignTarget() {
        return alignTarget;
    }

    /** @return how far the panorama has turned, eased from 0 to 1 and kept at 1 until the fade, or -1 when not turning. */
    public float alignProgress(long nowMs) {
        if (alignStartMs < 0L) {
            return -1f;
        }
        return ease(Math.min(1f, Math.max(0f, (nowMs - alignStartMs) / (float) ALIGN_MS)));
    }

    /** @return the angle a fraction t of the way from one angle to another, the short way round, not wrapped. */
    public static float lerpAngle(float from, float to, float t) {
        float delta = ((to - from) % 360f + 540f) % 360f - 180f;
        return from + delta * t;
    }

    private static float ease(float t) {
        return t * t * (3f - 2f * t);
    }

    /** How long the terrain screen has been kept past vanilla's close, 0 when it is not being kept. */
    public long holdMs(long nowMs) {
        return holdStartMs < 0L ? 0L : nowMs - holdStartMs;
    }

    /** @return true when the fade starts now: the caller captures the frame that is still on screen. */
    public boolean onScreenChange(boolean fromTerrainScreen, boolean toWorld, long nowMs) {
        if (!fromTerrainScreen) {
            return false;
        }
        boolean start = armed && toWorld;
        armed = false;
        resetHold();
        if (start) {
            startMs = nowMs;
        }
        return start;
    }

    /** Leaving the server or world: nothing carries over to the next connection. */
    public void onDisconnect() {
        armed = false;
        resetHold();
        stop();
    }

    private void resetHold() {
        holdStartMs = -1L;
        readySinceMs = -1L;
        alignStartMs = -1L;
        alignTarget = Float.NaN;
    }

    /** @return the opacity of the frozen frame, or -1 when no fade is running. */
    public float alpha(long nowMs) {
        if (startMs < 0L) {
            return -1f;
        }
        float t = (nowMs - startMs) / (float) DURATION_MS;
        if (t >= 1f) {
            stop();
            return -1f;
        }
        return 1f - ease(Math.max(t, 0f));
    }

    public void stop() {
        startMs = -1L;
    }
}
