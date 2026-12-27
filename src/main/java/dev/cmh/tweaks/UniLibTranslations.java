package dev.cmh.tweaks;

/** Compatibility with compact JSON values in UniLib's line-based locale reader. */
public final class UniLibTranslations {
    private UniLibTranslations() {}

    public static String value(String text, int start, int end) {
        // UniLib expects a space after the colon. For compact JSON the opening quote
        // is the first character, including for the valid empty value "".
        int actualStart = text.startsWith("\"") ? 1 : start;
        // A throw here empties the whole language, so values UniLib cannot cut (arrays, numbers,
        // a value on the next line) become empty instead.
        return actualStart <= end ? text.substring(actualStart, end) : "";
    }
}
