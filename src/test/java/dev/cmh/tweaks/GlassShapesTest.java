package dev.cmh.tweaks;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlassShapesTest {
    private final Object glass = new Object();
    private final Object stone = new Object();

    @BeforeEach
    void forgetEverything() {
        GlassShapes.onModelsReloaded();
    }

    @Test
    void unknownStateIsAskedToWeatherGlass() {
        assertNull(GlassShapes.whole(glass));
    }

    @Test
    void remembersEachStateUntilTheModelsReload() {
        GlassShapes.remember(glass, true);
        GlassShapes.remember(stone, false);
        assertEquals(Boolean.TRUE, GlassShapes.whole(glass));
        assertEquals(Boolean.FALSE, GlassShapes.whole(stone));

        GlassShapes.onModelsReloaded();
        assertNull(GlassShapes.whole(glass), "with MoreCulling, the shape follows the model of the resource pack");
        assertNull(GlassShapes.whole(stone));
    }

    @Test
    void scanLineGivesWeatherGlassResultAndTheKeptShapes() {
        GlassShapes.scanStarted();
        GlassShapes.whole(glass);
        GlassShapes.remember(glass, true);
        GlassShapes.whole(glass);
        String line = GlassShapes.scanDone(Map.of("deco", 3, "windows", 2));
        assertTrue(line.startsWith("Weather Glass scan: 5 glass blocks in 2 mods, 2 shapes asked (1 kept), "), line);
        assertTrue(line.endsWith(" ms"), line);
    }
}
