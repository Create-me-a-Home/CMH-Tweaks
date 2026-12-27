package dev.cmh.tweaks;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TipsTopLeftTest {
    /**
     * Where Tips 12.1.9 puts the top of its tip (TipRenderHandler.drawTip): y starts at the screen height minus 10,
     * then Bookshelf's renderLinesReversed draws the text and the title upwards, 10 px a line, with 3 px between them.
     */
    private static int tipsTop(int screenHeight, int textLines, int titleLines) {
        int y = screenHeight - 10;
        y -= textLines * 10;
        y -= 3;
        y -= titleLines * 10;
        return y;
    }

    @Test
    void theTipStartsTenPixelsFromTheTop() {
        for (int text = 0; text <= 8; text++) {
            for (int title = 0; title <= 2; title++) {
                assertEquals(10, tipsTop(TipsTopLeft.screenHeight(text, title), text, title), text + " + " + title);
            }
        }
    }

    @Test
    void onlyTips121IsMoved() {
        assertTrue(TipsTopLeft.supports("12.1.9"));
        assertTrue(TipsTopLeft.supports("12.1.0"));
        assertFalse(TipsTopLeft.supports("12.10.1"));
        assertFalse(TipsTopLeft.supports("12.2.0"));
        assertFalse(TipsTopLeft.supports("13.0.0"));
        assertFalse(TipsTopLeft.supports(""));
    }
}
