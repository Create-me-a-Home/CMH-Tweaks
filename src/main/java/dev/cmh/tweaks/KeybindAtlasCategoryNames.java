package dev.cmh.tweaks;

import net.minecraft.client.resource.language.I18n;

/**
 * Keybind Atlas: a category named with a CMH Tweaks language key (cmh.kc.*) shows in the game language. Keybind Atlas
 * saves the key itself, so the name follows a later change of language.
 */
public final class KeybindAtlasCategoryNames {
    private static final String PREFIX = "cmh.kc.";
    private static boolean saving;

    private KeybindAtlasCategoryNames() {
    }

    public static String shown(String name) {
        if (saving || name == null || !name.startsWith(PREFIX) || !I18n.hasTranslation(name)) return name;
        return I18n.translate(name);
    }

    /** Set while Keybind Atlas writes a category to its file. */
    public static void saving(boolean value) {
        saving = value;
    }
}
