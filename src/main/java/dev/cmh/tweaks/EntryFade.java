package dev.cmh.tweaks;

/**
 * When the first "Loading terrain" screen of a connection gives way to the world, its last image fades out over
 * the world. Portals and respawns also open that screen, but only {@code joinWorld} with no world yet arms the fade.
 */
public final class EntryFade {
    public static final long DURATION_MS = 1000L;

    private boolean armed;
    private long startMs = -1L;

    public void onJoinWorld(boolean firstWorld, boolean slsLoaded) {
        armed = firstWorld && !slsLoaded;
    }

    /** @return true when the fade starts now: the caller captures the frame that is still on screen. */
    public boolean onScreenChange(boolean fromTerrainScreen, boolean toWorld, long nowMs) {
        if (!fromTerrainScreen) {
            return false;
        }
        boolean start = armed && toWorld;
        armed = false;
        if (start) {
            startMs = nowMs;
        }
        return start;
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
        t = Math.max(t, 0f);
        return 1f - t * t * (3f - 2f * t);
    }

    public void stop() {
        startMs = -1L;
    }
}
