package dev.cmh.tweaks;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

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
}
