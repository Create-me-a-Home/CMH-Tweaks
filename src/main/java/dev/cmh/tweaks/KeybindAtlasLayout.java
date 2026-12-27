package dev.cmh.tweaks;

import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

/**
 * Keybind Atlas: on the first launch, draws a French or Belgian AZERTY keyboard when the player has one, instead of its
 * default US QWERTY. Runs once (marker in config/cmh_tweaks) and never replaces a layout already in Keybind Atlas's file.
 */
public final class KeybindAtlasLayout {
    private static final Logger LOGGER = LoggerFactory.getLogger("CMH Tweaks");
    private static final Pattern LAYOUT_LINE = Pattern.compile("(?m)^\\s*keyboardLayout\\s*=");

    private KeybindAtlasLayout() {
    }

    /**
     * The Keybind Atlas layout for the characters the keyboard types at the Q, W and / places of a QWERTY keyboard, or
     * null to keep its default. AZERTY types "a" and "z" there; "/" types "!" on French AZERTY and "=" on Belgian.
     */
    static String guess(String q, String w, String slash) {
        if (!"a".equalsIgnoreCase(q) || !"z".equalsIgnoreCase(w)) return null;
        if ("!".equals(slash)) return "FRENCH_AZERTY";
        if ("=".equals(slash)) return "BELGIAN_AZERTY";
        return null;
    }

    /** True when Keybind Atlas's file already names a layout: chosen by the player, so it is kept. */
    static boolean layoutChosen(String toml) {
        return LAYOUT_LINE.matcher(toml).find();
    }

    /** Called once the game window exists, as glfwGetKeyName needs GLFW. */
    public static void detectOnce() {
        FabricLoader loader = FabricLoader.getInstance();
        if (!loader.isModLoaded("keybindatlas")) return;
        Path marker = loader.getConfigDir().resolve("cmh_tweaks").resolve("keybindatlas-layout.txt");
        if (Files.exists(marker)) return;
        try {
            Path atlasConfig = loader.getConfigDir().resolve("keybindatlas-client.toml");
            String result;
            if (Files.exists(atlasConfig) && layoutChosen(Files.readString(atlasConfig))) {
                result = "kept the layout already in keybindatlas-client.toml";
            } else {
                String layout = guess(GLFW.glfwGetKeyName(GLFW.GLFW_KEY_Q, 0), GLFW.glfwGetKeyName(GLFW.GLFW_KEY_W, 0),
                        GLFW.glfwGetKeyName(GLFW.GLFW_KEY_SLASH, 0));
                if (layout == null) {
                    result = "kept US_QWERTY";
                } else {
                    setLayout(layout);
                    result = "set " + layout;
                }
            }
            Files.createDirectories(marker.getParent());
            Files.writeString(marker, "# CMH Tweaks detects the keyboard layout for Keybind Atlas once, on the first launch.\n"
                    + result + "\n");
            LOGGER.info("Keybind Atlas keyboard layout: {}", result);
        } catch (Exception | LinkageError e) {
            LOGGER.warn("Could not set the Keybind Atlas keyboard layout", e);
        }
    }

    /** Through Keybind Atlas's own setter, which also saves its file. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setLayout(String layout) throws ReflectiveOperationException {
        Class preset = Class.forName("com.example.keybindatlas.layout.KeyboardLayouts$MainLayoutPreset");
        Class.forName("com.example.keybindatlas.KeybindAtlasClientConfig").getMethod("setKeyboardLayout", preset)
                .invoke(null, Enum.valueOf(preset, layout));
    }
}
