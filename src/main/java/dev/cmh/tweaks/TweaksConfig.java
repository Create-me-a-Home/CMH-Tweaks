package dev.cmh.tweaks;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

/** One switch per tweak, in config/cmh_tweaks/tweaks.properties, read once at startup. */
public record TweaksConfig(boolean weatherGlassShapeCache, boolean tclayerRegexFix, boolean tipsTopLeft) {
    private static final String HEADER = "# CMH Tweaks: one switch per tweak, true or false. Restart the game after a change.\n";
    /** Each switch with its comment; all are on by default. A file from an older version gets the switches it lacks. */
    private static final String[][] SWITCHES = {
            {"weatherGlassShapeCache", "Weather Glass: remember which blocks are full cubes, instead of preparing every model again after each join."},
            {"tclayerRegexFix", "TCLayer 3.8.1-beta.14: compile its slot group name pattern once, instead of on every accessory tag check."},
            {"tipsTopLeft", "Tips 12.1: show the tips of loading screens at the top left instead of the bottom left."},
    };

    public static TweaksConfig get() {
        return Holder.CONFIG;
    }

    static TweaksConfig load(Path file) {
        Properties properties = new Properties();
        try {
            if (Files.exists(file)) {
                String text = Files.readString(file);
                properties.load(new StringReader(text));
                StringBuilder missing = new StringBuilder();
                for (String[] s : SWITCHES) {
                    if (!properties.containsKey(s[0])) missing.append("# ").append(s[1]).append('\n').append(s[0]).append("=true\n");
                }
                if (!missing.isEmpty()) {
                    Files.writeString(file, (text.isEmpty() || text.endsWith("\n") ? "" : "\n") + missing, StandardOpenOption.APPEND);
                }
            } else {
                StringBuilder all = new StringBuilder(HEADER);
                for (String[] s : SWITCHES) all.append("# ").append(s[1]).append('\n').append(s[0]).append("=true\n");
                Files.createDirectories(file.getParent());
                Files.writeString(file, all);
            }
        } catch (IOException e) {
            LoggerFactory.getLogger("CMH Tweaks").warn("Could not read {}, using the defaults", file, e);
        }
        return new TweaksConfig(flag(properties, "weatherGlassShapeCache", true), flag(properties, "tclayerRegexFix", true),
                flag(properties, "tipsTopLeft", true));
    }

    private static boolean flag(Properties properties, String key, boolean byDefault) {
        return Boolean.parseBoolean(properties.getProperty(key, String.valueOf(byDefault)).trim());
    }

    private static final class Holder {
        static final TweaksConfig CONFIG = load(FabricLoader.getInstance().getConfigDir().resolve("cmh_tweaks").resolve("tweaks.properties"));
    }
}
