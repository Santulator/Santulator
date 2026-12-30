/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.writer;

import io.github.santulator.core.I18nBundleProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.openpdf.text.exceptions.BadPasswordException;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.PdfWriter;
import org.openpdf.text.pdf.parser.PdfTextExtractor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
    Albert          | Beryl
    José Ñandú      | Zoë Müller
    Zoë Müller      | O’Brien
    O’Brien         | José Ñandú
    Fiona Griffiths | Łukasz Żak
    Łukasz Żak      | Γιώργος
    Γιώργος         | Дмитрий
    Дмитрий         | Fiona Griffiths
    """)
    public void testText(final String giver, final String receiver) throws Exception {
        assertEquals(List.of(giver, PHRASE, receiver), readLines(write(giver, receiver, PASSWORD)));
    }

    @Test
    public void testSeparateAccents() throws Exception {
        assertEquals(List.of("José", PHRASE, "Dvořák"), readLines(write("Jose\u0301", "Dvor\u030Ca\u0301k", PASSWORD)));
    }

    @ParameterizedTest
    @ValueSource(strings = {PASSWORD, "año"})
    public void testPassword(final String password) throws Exception {
        byte[] pdf = write(GIVER, RECEIVER, password);

        try (PdfReader reader = open(pdf, password)) {
            assertAll(
                () -> assertEquals(PdfWriter.ENCRYPTION_AES_256_V3, reader.getCryptoMode(), "Encryption"),
                () -> assertThrows(BadPasswordException.class, () -> new PdfReader(pdf), "No password")
            );
        }
    }

    @ParameterizedTest(name = "{0} opens with {1}")
    @CsvSource(delimiter = '|', textBlock = """
    secret    | secret               | false
    año       | año                  | false
    año       | an\u0303o            | true
    an\u0303o | año                  | false
    pässwörd  | pa\u0308sswo\u0308rd | true
    """)
    public void testPasswordAccents(final String password, final String typed, final boolean isOwner) throws Exception {
        try (PdfReader reader = open(write(GIVER, RECEIVER, password), typed)) {
            reader.setModificationAllowedWithoutOwnerPassword(false);

            assertEquals(isOwner, reader.isOpenedWithFullPermissions(), "Full permissions");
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
        try (PdfReader reader = open(pdf, PASSWORD)) {
            return new PdfTextExtractor(reader).getTextFromPage(1)
                .lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .toList();
        }
    }

    private PdfReader open(final byte[] pdf, final String password) throws IOException {
        return new PdfReader(pdf, password.getBytes(StandardCharsets.UTF_8));
    }
}
