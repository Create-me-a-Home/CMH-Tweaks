package dev.cmh.tweaks;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * A second "open command" action, on "/" by default. Minecraft 1.20.1 gives each action one key, so the pack can put
 * the command on the key that types ":" in AZERTY (period) while QWERTY keeps "/".
 */
public final class SlashCommandKey {
    public static final KeyBinding KEY = new KeyBinding("key.cmh_tweaks.command_slash", InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_SLASH, "key.categories.multiplayer");

    private SlashCommandKey() {
    }
}
