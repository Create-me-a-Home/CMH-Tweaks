package dev.cmh.tweaks;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntryFadeTest {
    private static EntryFade startedAt(long nowMs) {
        EntryFade fade = new EntryFade();
        fade.onJoinWorld(true, false);
        assertTrue(fade.onScreenChange(true, true, nowMs));
        return fade;
    }

    @Test
    void startsOnceAfterFirstJoin() {
        EntryFade fade = new EntryFade();
        fade.onJoinWorld(true, false);
        assertTrue(fade.onScreenChange(true, true, 0));
        assertFalse(fade.onScreenChange(true, true, 10));
    }

    @Test
    void noFadeOnDimensionChange() {
        EntryFade fade = new EntryFade();
        fade.onJoinWorld(false, false);
        assertFalse(fade.onScreenChange(true, true, 0));
    }

    @Test
    void noFadeWithoutJoin() {
        assertFalse(new EntryFade().onScreenChange(true, true, 0));
    }

    @Test
    void terrainScreenReplacedByAnotherScreenDisarms() {
        EntryFade fade = new EntryFade();
        fade.onJoinWorld(true, false);
        assertFalse(fade.onScreenChange(true, false, 0));
        assertFalse(fade.onScreenChange(true, true, 5));
    }

    @Test
    void otherScreenChangesKeepItArmed() {
        EntryFade fade = new EntryFade();
        fade.onJoinWorld(true, false);
        assertFalse(fade.onScreenChange(false, false, 0));
        assertTrue(fade.onScreenChange(true, true, 1));
    }

    @Test
    void skippedWhenSmoothLoadingScreenIsLoaded() {
        EntryFade fade = new EntryFade();
        fade.onJoinWorld(true, true);
        assertFalse(fade.onScreenChange(true, true, 0));
    }

    @Test
    void alphaCurve() {
        EntryFade fade = startedAt(1000);
        assertEquals(1f, fade.alpha(1000));
        assertEquals(0.84375f, fade.alpha(1250));
        assertEquals(0.5f, fade.alpha(1500));
        assertEquals(-1f, fade.alpha(2000));
        assertEquals(-1f, fade.alpha(1500));
    }

    @Test
    void notRunningIsMinusOne() {
        assertEquals(-1f, new EntryFade().alpha(0));
    }

    @Test
    void stopEndsTheFade() {
        EntryFade fade = startedAt(0);
        fade.stop();
        assertEquals(-1f, fade.alpha(100));
    }
}
