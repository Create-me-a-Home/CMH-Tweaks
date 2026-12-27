package dev.cmh.tweaks;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TweaksConfigTest {
    @Test
    void missingFileIsWrittenWithTheDefaults(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("cmh_tweaks").resolve("tweaks.properties");
        assertEquals(new TweaksConfig(true, true, true), TweaksConfig.load(file));
        String written = Files.readString(file);
        assertTrue(written.contains("weatherGlassShapeCache=true"));
        assertTrue(written.contains("tclayerRegexFix=true"));
        assertTrue(written.contains("tipsTopLeft=true"));
    }

    @Test
    void eachKeyTurnsOnlyItsTweak(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("tweaks.properties");
        // the other keys were switches of the join-perf test builds: a file that still has them loads the same
        Files.writeString(file, "weatherGlassShapeCache=false\nfoliageJoinBudget=false\nholdUntilEmiLoaded = true\naccessoriesSlotCache=false\ntipsTopLeft = false\n");
        assertEquals(new TweaksConfig(false, true, false), TweaksConfig.load(file));
    }

    @Test
    void anOlderFileGetsTheMissingKeysAndKeepsThePlayersLines(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("tweaks.properties");
        // a 1.2.0 file, edited by the player, without a newline at the end
        String older = "# my own note\nweatherGlassShapeCache=false\ntclayerRegexFix=true";
        Files.writeString(file, older);
        assertEquals(new TweaksConfig(false, true, true), TweaksConfig.load(file));
        String now = Files.readString(file);
        assertTrue(now.startsWith(older + "\n"), now);
        assertTrue(now.endsWith("\n# Tips 12.1: show the tips of loading screens at the top left instead of the bottom left.\ntipsTopLeft=true\n"), now);
        assertEquals(1, now.split("weatherGlassShapeCache", -1).length - 1, now);
        // a second start finds every key and leaves the file alone
        assertEquals(new TweaksConfig(false, true, true), TweaksConfig.load(file));
        assertEquals(now, Files.readString(file));
    }
}
