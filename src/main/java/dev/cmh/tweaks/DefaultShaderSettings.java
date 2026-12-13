package dev.cmh.tweaks;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/**
 * Default shader pack settings for the modpack: copies config/cmh_tweaks/shaderpacks/*.txt into shaderpacks/ when
 * the player has no settings file for that pack yet, the way YOSBR does for options.txt. Existing files are never
 * overwritten, so settings changed in game survive pack updates.
 */
public class DefaultShaderSettings implements PreLaunchEntrypoint {
    private static final Logger LOGGER = LoggerFactory.getLogger("CMH Tweaks");

    @Override
    public void onPreLaunch() {
        FabricLoader loader = FabricLoader.getInstance();
        Path source = loader.getConfigDir().resolve("cmh_tweaks").resolve("shaderpacks");
        Path target = loader.getGameDir().resolve("shaderpacks");
        if (!Files.isDirectory(source)) return;
        try (Stream<Path> files = Files.list(source)) {
            for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".txt"))::iterator) {
                Path dest = target.resolve(file.getFileName().toString());
                if (Files.exists(dest)) continue;
                Files.createDirectories(target);
                Files.copy(file, dest);
                LOGGER.info("Default shader settings applied: {}", dest.getFileName());
            }
        } catch (IOException e) {
            LOGGER.warn("Could not apply default shader settings", e);
        }
    }
}
