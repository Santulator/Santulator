package io.github.santulator.writer;

import io.github.santulator.core.SantaException;
import org.openpdf.text.pdf.BaseFont;

import java.io.IOException;
import java.text.Normalizer;

final class PdfFontTool {
    private static final String FONT_ITALIC = "/fonts/LiberationSerif-Italic.ttf";

    private static final String FONT_BOLD_ITALIC = "/fonts/LiberationSerif-BoldItalic.ttf";

    private PdfFontTool() {
        // Prevent instantiation - all methods are static
    }

    static BaseFont phraseFont() {
        return loadFont(FONT_ITALIC);
    }

    static BaseFont nameFont() {
        return loadFont(FONT_BOLD_ITALIC);
    }

    static String joinAccents(final String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFC);
    }

    private static BaseFont loadFont(final String path) {
        try {
            return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        } catch (final IOException e) {
            String message = "Unable to load font '%s'"
                .formatted(path);

            throw new SantaException(message, e);
        }
    }
}
