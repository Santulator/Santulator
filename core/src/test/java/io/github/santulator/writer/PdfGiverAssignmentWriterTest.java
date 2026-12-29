/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.writer;

import io.github.santulator.core.CoreConstants;
import io.github.santulator.core.I18nBundleProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openpdf.text.exceptions.BadPasswordException;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PdfGiverAssignmentWriterTest {
    private static final String GIVER = "Albert";

    private static final String RECEIVER = "Beryl";

    private static final String PHRASE = "buy a present for";

    private static final String PASSWORD = "secret";

    private static final String NO_PASSWORD = "";

    private final I18nBundleProvider bundleProvider = new TestBundleProvider();

    private final GiverAssignmentWriter target = new PdfGiverAssignmentWriter(bundleProvider);

    @ParameterizedTest(name = "{0} gives to {1}")
    @CsvSource(delimiter = '|', textBlock = """
    Albert     | Beryl
    José Ñandú | Zoë Müller
    Zoë Müller | O’Brien
    O’Brien    | José Ñandú
    """)
    public void testText(final String giver, final String receiver) throws Exception {
        assertEquals(List.of(giver, PHRASE, receiver), readLines(write(giver, receiver, PASSWORD)));
    }

    @Test
    public void testPassword() throws Exception {
        byte[] pdf = write(GIVER, RECEIVER, PASSWORD);

        try (PdfReader reader = open(pdf)) {
            assertAll(
                () -> assertTrue(reader.isEncrypted(), "Encrypted"),
                () -> assertThrows(BadPasswordException.class, () -> new PdfReader(pdf), "No password")
            );
        }
    }

    @Test
    public void testNoPassword() throws Exception {
        try (PdfReader reader = new PdfReader(write(GIVER, RECEIVER, NO_PASSWORD))) {
            assertFalse(reader.isEncrypted(), "Encrypted");
        }
    }

    private byte[] write(final String giver, final String receiver, final String password) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        target.writeGiverAssignment("test.pdf", WriterTestTool.assignment(giver, receiver), out, password);

        return out.toByteArray();
    }

    private List<String> readLines(final byte[] pdf) throws IOException {
        try (PdfReader reader = open(pdf)) {
            return new PdfTextExtractor(reader).getTextFromPage(1)
                .lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .toList();
        }
    }

    private PdfReader open(final byte[] pdf) throws IOException {
        return new PdfReader(pdf, PASSWORD.getBytes(CoreConstants.CHARSET));
    }
}
