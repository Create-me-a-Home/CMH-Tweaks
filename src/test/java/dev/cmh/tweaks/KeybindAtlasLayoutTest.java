package dev.cmh.tweaks;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeybindAtlasLayoutTest {
    /** What glfwGetKeyName gives at the Q, W and / places of a QWERTY keyboard, for each keyboard. */
    @Test
    void eachKeyboardGetsItsLayout() {
        String[][] table = {
                // q, w, slash, expected layout (null: Keybind Atlas keeps US QWERTY)
                {"a", "z", "!", "FRENCH_AZERTY"},
                {"a", "z", "=", "BELGIAN_AZERTY"},
                {"A", "Z", "!", "FRENCH_AZERTY"},
                {"q", "w", "/", null},     // US and UK QWERTY
                {"q", "w", "-", null},     // German QWERTZ
                {"q", "w", "'", null},     // Swiss QWERTZ
                {"q", "w", "-", null},     // Spanish QWERTY
                {"a", "z", "?", null},     // another AZERTY: left as it is
                {null, null, null, null},  // no name for these keys
        };
        for (String[] row : table) {
            assertEquals(row[3], KeybindAtlasLayout.guess(row[0], row[1], row[2]), String.join(" ", String.valueOf(row[0]),
                    String.valueOf(row[1]), String.valueOf(row[2])));
        }
    }

    @Test
    void aLayoutInTheFileIsKept() {
        assertTrue(KeybindAtlasLayout.layoutChosen("[display]\n\tfKeysEnabled = true\n\tkeyboardLayout = \"US_QWERTY\"\n"));
        assertTrue(KeybindAtlasLayout.layoutChosen("[display]\r\nkeyboardLayout=\"BELGIAN_AZERTY\"\r\n"));
        assertFalse(KeybindAtlasLayout.layoutChosen("[display]\n\tfKeysEnabled = true\n"));
        assertFalse(KeybindAtlasLayout.layoutChosen("[display]\n\t#Keyboard layout shown. keyboardLayout = \"X\"\n"));
        assertNull(KeybindAtlasLayout.guess("", "", ""));
    }
}
