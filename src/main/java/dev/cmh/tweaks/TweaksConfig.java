package dev.cmh.tweaks;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** One switch per tweak, in config/cmh_tweaks/tweaks.properties, read once at startup. */
public record TweaksConfig(boolean weatherGlassShapeCache, boolean foliageJoinBudget, boolean holdUntilEmiLoaded,
                           boolean tclayerRegexFix, boolean accessoriesSlotCache) {
    private static final String DEFAULT_FILE = """
            # CMH Tweaks: one switch per tweak, true or false. Restart the game after a change.
            # Weather Glass: remember which blocks are full cubes, instead of preparing every model again after each join.
            weatherGlassShapeCache=true
            # Interactive Foliage 2.3: at most 4 ms of foliage work per frame, from the join until 30 s after the entry fade.
            foliageJoinBudget=true
            # EMI: keep "Loading terrain" until EMI has finished loading, 15 s more at most.
            holdUntilEmiLoaded=false
            # TCLayer 3.8.1-beta.14: compile its slot group name pattern once, instead of on every accessory tag check.
            tclayerRegexFix=true
            # Accessories 1.0.0-beta.49: remember which slots each item fits, until the server sends new tags.
            accessoriesSlotCache=true
            """;

    public static TweaksConfig get() {
        return Holder.CONFIG;
    }

    static TweaksConfig load(Path file) {
        Properties properties = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file)) {
                    properties.load(reader);
                }
            } else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULT_FILE);
            }
        } catch (IOException e) {
            LoggerFactory.getLogger("CMH Tweaks").warn("Could not read {}, using the defaults", file, e);
        }
        return new TweaksConfig(flag(properties, "weatherGlassShapeCache", true),
                flag(properties, "foliageJoinBudget", true), flag(properties, "holdUntilEmiLoaded", false),
                flag(properties, "tclayerRegexFix", true), flag(properties, "accessoriesSlotCache", true));
    }

    private static boolean flag(Properties properties, String key, boolean byDefault) {
        return Boolean.parseBoolean(properties.getProperty(key, String.valueOf(byDefault)).trim());
    }

    private static final class Holder {
        static final TweaksConfig CONFIG = load(FabricLoader.getInstance().getConfigDir().resolve("cmh_tweaks").resolve("tweaks.properties"));
    }
}
