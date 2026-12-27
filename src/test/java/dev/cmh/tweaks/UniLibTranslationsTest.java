package dev.cmh.tweaks;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class UniLibTranslationsTest {
    @Test
    void acceptsEmptyAndNonemptyCompactValues() {
        assertEquals("", UniLibTranslations.value("\"\",", 2, 1));
        assertEquals("Bonjour", UniLibTranslations.value("\"Bonjour\",", 2, 8));
    }

    @Test
    void preservesOrdinarySpacedValues() {
        assertEquals("Bonjour", UniLibTranslations.value(" \"Bonjour\",", 2, 9));
        assertEquals("", UniLibTranslations.value(" \"\",", 2, 2));
    }

    @Test
    void neverThrowsOnValuesUniLibCannotCut() {
        assertEquals("", UniLibTranslations.value("\"\"", 2, 1)); // compact empty value on the last line
        assertEquals("", UniLibTranslations.value(" [", 2, 1)); // array value
        assertEquals("", UniLibTranslations.value("", 2, -1)); // value on the next line
    }
}
