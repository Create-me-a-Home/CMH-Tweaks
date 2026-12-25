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
        assertEquals(new TweaksConfig(true, true, false, true, true), TweaksConfig.load(file));
        String written = Files.readString(file);
        assertTrue(written.contains("weatherGlassShapeCache=true"));
        assertTrue(written.contains("foliageJoinBudget=true"));
        assertTrue(written.contains("holdUntilEmiLoaded=false"));
        assertTrue(written.contains("tclayerRegexFix=true"));
        assertTrue(written.contains("accessoriesSlotCache=true"));
    }

    @Test
    void eachKeyTurnsOnlyItsTweak(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("tweaks.properties");
        Files.writeString(file, "foliageJoinBudget=false\nholdUntilEmiLoaded = true\n");
        assertEquals(new TweaksConfig(true, false, true, true, true), TweaksConfig.load(file));
    }
}
