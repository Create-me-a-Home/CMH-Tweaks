package dev.cmh.tweaks;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FoliageBudgetTest {
    private static final long MOD_MAX = 16_000_000L;
    private static final long CAP = 4_000_000L;

    @Test
    void noCapBeforeAnyJoin() {
        assertEquals(MOD_MAX, new FoliageBudget().maxBudget(MOD_MAX, 1_000));
    }

    @Test
    void capsFromTheJoinUntil30SecondsAfterTheFade() {
        FoliageBudget budget = new FoliageBudget();
        budget.onJoinWorld(0);
        assertEquals(CAP, budget.maxBudget(MOD_MAX, 5_000), "while the terrain screen is open");
        budget.onTerrainScreenClosed(10_000);
        assertEquals(CAP, budget.maxBudget(MOD_MAX, 40_999), "1 s of fade, then 30 s");
        assertEquals(MOD_MAX, budget.maxBudget(MOD_MAX, 41_000));
    }

    @Test
    void keepsASmallerMaxOfTheMod() {
        FoliageBudget budget = new FoliageBudget();
        budget.onJoinWorld(0);
        assertEquals(2_000_000L, budget.maxBudget(2_000_000L, 1));
    }

    @Test
    void disconnectEndsTheCap() {
        FoliageBudget budget = new FoliageBudget();
        budget.onJoinWorld(0);
        budget.onDisconnect();
        budget.onTerrainScreenClosed(100);
        assertEquals(MOD_MAX, budget.maxBudget(MOD_MAX, 200));
    }

    @Test
    void anotherWorldRestartsTheWindow() {
        FoliageBudget budget = new FoliageBudget();
        budget.onJoinWorld(0);
        budget.onTerrainScreenClosed(1_000);
        assertEquals(MOD_MAX, budget.maxBudget(MOD_MAX, 40_000));
        budget.onJoinWorld(50_000);
        assertEquals(CAP, budget.maxBudget(MOD_MAX, 50_001), "a dimension change loads its chunks again");
    }

    @Test
    void onlyInteractiveFoliage23IsSupported() {
        assertTrue(FoliageBudget.supports("2.3.1"));
        assertTrue(FoliageBudget.supports("2.3.0"));
        assertTrue(FoliageBudget.supports("2.3.12+fabric"));
        assertFalse(FoliageBudget.supports("2.4.0"));
        assertFalse(FoliageBudget.supports("2.30.1"));
        assertFalse(FoliageBudget.supports("3.0.0"));
        assertFalse(FoliageBudget.supports("1.2.3"));
    }
}
