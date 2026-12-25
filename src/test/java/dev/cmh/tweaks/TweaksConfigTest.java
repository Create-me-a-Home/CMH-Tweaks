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
        assertEquals(new TweaksConfig(true, true), TweaksConfig.load(file));
        String written = Files.readString(file);
        assertTrue(written.contains("weatherGlassShapeCache=true"));
        assertTrue(written.contains("tclayerRegexFix=true"));
    }

    @Test
    void eachKeyTurnsOnlyItsTweak(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("tweaks.properties");
        // the other keys were switches of the join-perf test builds: a file that still has them loads the same
        Files.writeString(file, "weatherGlassShapeCache=false\nfoliageJoinBudget=false\nholdUntilEmiLoaded = true\naccessoriesSlotCache=false\n");
        assertEquals(new TweaksConfig(false, true), TweaksConfig.load(file));
    }
}
