package io.github.santulator.writer;

import org.openpdf.text.pdf.BaseFont;

import java.lang.Character.UnicodeBlock;

import static java.util.stream.Collectors.joining;

public final class PrintableNameTool {
    private PrintableNameTool() {
        // Prevent instantiation - all methods are static
    }

    public static String findUnprintable(final String name) {
        BaseFont font = PdfFontTool.nameFont();

        return name.codePoints()
            .filter(PrintableNameTool::isVisible)
            .filter(c -> !font.charExists(c) || isRightToLeft(c))
            .distinct()
            .mapToObj(Character::toString)
            .collect(joining());
    }

    private static boolean isVisible(final int character) {
        return !Character.isWhitespace(character)
            && !Character.isIdentifierIgnorable(character)
            && UnicodeBlock.of(character) != UnicodeBlock.VARIATION_SELECTORS;
    }

    private static boolean isRightToLeft(final int character) {
        return Character.getDirectionality(character) == Character.DIRECTIONALITY_RIGHT_TO_LEFT;
    }
}
