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

    private static EntryFade armed() {
        EntryFade fade = new EntryFade();
        fade.onJoinWorld(true, false);
        return fade;
    }

    @Test
    void holdsUntilTerrainIsReadyForHalfASecond() {
        EntryFade fade = armed();
        assertTrue(fade.holdTerrainScreen(false, 0));
        assertTrue(fade.holdTerrainScreen(true, 100));
        assertTrue(fade.holdTerrainScreen(true, 599));
        assertFalse(fade.holdTerrainScreen(true, 600));
    }

    @Test
    void readyFlickerRestartsTheWait() {
        EntryFade fade = armed();
        assertTrue(fade.holdTerrainScreen(true, 0));
        assertTrue(fade.holdTerrainScreen(false, 300));
        assertTrue(fade.holdTerrainScreen(true, 400));
        assertTrue(fade.holdTerrainScreen(true, 899));
        assertFalse(fade.holdTerrainScreen(true, 900));
    }

    @Test
    void givesUpAfterFifteenSeconds() {
        EntryFade fade = armed();
        assertTrue(fade.holdTerrainScreen(false, 1000));
        assertTrue(fade.holdTerrainScreen(false, 15999));
        assertFalse(fade.holdTerrainScreen(false, 16000));
    }

    @Test
    void neverHoldsWithoutTheFade() {
        assertFalse(new EntryFade().holdTerrainScreen(false, 0));
        EntryFade portal = new EntryFade();
        portal.onJoinWorld(false, false);
        assertFalse(portal.holdTerrainScreen(false, 0));
        EntryFade sls = new EntryFade();
        sls.onJoinWorld(true, true);
        assertFalse(sls.holdTerrainScreen(false, 0));
    }

    @Test
    void fadeStartsWhenTheHoldEnds() {
        EntryFade fade = armed();
        assertEquals(0L, fade.holdMs(0));
        assertTrue(fade.holdTerrainScreen(false, 0));
        assertFalse(fade.holdTerrainScreen(false, 15000));
        assertEquals(15000L, fade.holdMs(15000));
        assertTrue(fade.onScreenChange(true, true, 15000));
        assertFalse(fade.holdTerrainScreen(false, 15050));
        assertEquals(0L, fade.holdMs(15050));
    }

    @Test
    void newJoinRestartsTheHold() {
        EntryFade fade = armed();
        assertTrue(fade.holdTerrainScreen(false, 0));
        assertFalse(fade.onScreenChange(true, false, 5000));
        fade.onJoinWorld(true, false);
        assertTrue(fade.holdTerrainScreen(false, 20000));
    }

    @Test
    void anotherScreenDuringTheHoldCancelsHoldAndFade() {
        EntryFade fade = armed();
        assertTrue(fade.holdTerrainScreen(false, 0));
        assertFalse(fade.onScreenChange(true, false, 100));
        assertFalse(fade.holdTerrainScreen(false, 200));
        assertFalse(fade.onScreenChange(true, true, 300));
    }

    @Test
    void disconnectDuringTheHoldLeavesNoState() {
        EntryFade fade = armed();
        assertTrue(fade.holdTerrainScreen(true, 0));
        assertFalse(fade.onScreenChange(true, false, 100));
        fade.onJoinWorld(true, false);
        assertTrue(fade.holdTerrainScreen(true, 20000));
        assertTrue(fade.holdTerrainScreen(true, 20499));
        assertFalse(fade.holdTerrainScreen(true, 20500));
    }

    @Test
    void waitRadiusFollowsTheServerViewDistance() {
        assertEquals(2, EntryFade.waitRadius(2));
        assertEquals(3, EntryFade.waitRadius(3));
        assertEquals(3, EntryFade.waitRadius(12));
        assertEquals(0, EntryFade.waitRadius(0));
    }

    @Test
    void armedWhileTheConnectionLoads() {
        EntryFade fade = new EntryFade();
        assertFalse(fade.isArmed());
        fade.onJoinWorld(true, false);
        assertTrue(fade.isArmed());
        assertTrue(fade.holdTerrainScreen(false, 0));
        assertTrue(fade.isArmed());
        assertTrue(fade.onScreenChange(true, true, 15000));
        assertFalse(fade.isArmed());
    }

    @Test
    void disconnectBeforeTheTerrainScreenLeavesNoState() {
        EntryFade fade = armed();
        assertTrue(fade.holdTerrainScreen(false, 0));
        fade.onDisconnect();
        assertFalse(fade.isArmed());
        assertFalse(fade.holdTerrainScreen(false, 100));
        assertFalse(fade.onScreenChange(true, true, 200));
        assertEquals(-1f, startedThenDisconnected().alpha(10));
    }

    private static EntryFade startedThenDisconnected() {
        EntryFade fade = startedAt(0);
        fade.onDisconnect();
        return fade;
    }

    @Test
    void panoramaTurnsToThePlayerAfterTheHold() {
        EntryFade fade = armed();
        assertTrue(fade.holdTerrainScreen(true, 0));
        assertFalse(fade.holdTerrainScreen(true, 500));
        assertEquals(-1f, fade.alignProgress(500));
        assertTrue(fade.aligning(90f, 500));
        assertEquals(90f, fade.alignTarget());
        assertEquals(0f, fade.alignProgress(500));
        assertEquals(0.5f, fade.alignProgress(1100));
        assertTrue(fade.aligning(30f, 1699));
        assertEquals(90f, fade.alignTarget());
        assertFalse(fade.aligning(90f, 1700));
        assertEquals(1f, fade.alignProgress(1700));
        assertTrue(fade.onScreenChange(true, true, 1700));
        assertEquals(-1f, fade.alignProgress(1750));
    }

    @Test
    void noTurnWithoutATarget() {
        EntryFade fade = armed();
        assertFalse(fade.aligning(Float.NaN, 0));
        assertEquals(-1f, fade.alignProgress(0));
        assertFalse(new EntryFade().aligning(90f, 0));
    }

    @Test
    void disconnectDuringTheTurnLeavesNoState() {
        EntryFade fade = armed();
        assertTrue(fade.aligning(90f, 0));
        fade.onDisconnect();
        assertEquals(-1f, fade.alignProgress(100));
        fade.onJoinWorld(true, false);
        assertEquals(-1f, fade.alignProgress(200));
    }

    @Test
    void lerpAngleTakesTheShortWay() {
        assertEquals(45f, EntryFade.lerpAngle(0f, 90f, 0.5f));
        assertEquals(360f, EntryFade.lerpAngle(350f, 10f, 0.5f));
        assertEquals(0f, EntryFade.lerpAngle(10f, 350f, 0.5f));
        assertEquals(-90f, EntryFade.lerpAngle(0f, 270f, 1f));
    }

    @Test
    void stopEndsTheFade() {
        EntryFade fade = startedAt(0);
        fade.stop();
        assertEquals(-1f, fade.alpha(100));
    }
}
