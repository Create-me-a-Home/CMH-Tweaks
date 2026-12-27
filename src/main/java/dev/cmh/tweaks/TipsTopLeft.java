package dev.cmh.tweaks;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

/**
 * Tips 12.1 draws its tip at the bottom left of loading screens: from the screen height minus 10 px, the text, a 3 px
 * gap and the title go up, 10 px a line (Bookshelf's renderLinesReversed). Handing Tips a smaller screen height puts
 * the same block 10 px from the top instead; nothing else of its drawing changes.
 */
public final class TipsTopLeft {
    private static final int MARGIN = 10;
    private static final int GAP = 3;
    private static final int LINE = 10;

    private TipsTopLeft() {
    }

    /** The screen height that makes Tips start a tip of these many lines MARGIN px from the top. */
    public static int screenHeight(int textLines, int titleLines) {
        return MARGIN + LINE * (textLines + titleLines) + GAP + MARGIN;
    }

    public static boolean supports(String version) {
        return version.startsWith("12.1.");
    }

    /** Config switch on, and the Tips version this was measured on. */
    public static boolean enabled() {
        return Enabled.VALUE;
    }

    private static final class Enabled {
        static final boolean VALUE = compute();

        private static boolean compute() {
            if (!TweaksConfig.get().tipsTopLeft()) return false;
            String version = FabricLoader.getInstance().getModContainer("tipsmod")
                    .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("");
            if (supports(version)) return true;
            LoggerFactory.getLogger("CMH Tweaks").warn("Tips {} is not 12.1: its tips stay at the bottom left", version);
            return false;
        }
    }
}
