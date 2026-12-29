package io.github.santulator.writer;

import java.text.Normalizer;
import java.text.Normalizer.Form;

final class AccentTool {
    private AccentTool() {
        // Prevent instantiation - all methods are static
    }

    static String joinAccents(final String text) {
        return Normalizer.normalize(text, Form.NFC);
    }

    static String splitAccents(final String text) {
        return Normalizer.normalize(text, Form.NFD);
    }
}
