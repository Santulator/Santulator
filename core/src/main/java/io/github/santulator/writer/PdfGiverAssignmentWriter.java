/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.writer;

import io.github.santulator.core.CoreConstants;
import io.github.santulator.core.I18nBundleProvider;
import io.github.santulator.core.SantaException;
import io.github.santulator.model.GiverAssignment;
import org.apache.commons.lang3.StringUtils;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.Image;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;

@SuppressWarnings("PMD.LooseCoupling") // OpenPDF has no interface for Paragraph
public final class PdfGiverAssignmentWriter implements GiverAssignmentWriter {
    public static final String FORMAT_SUFFIX = ".pdf";

    private static final String KEY_PHRASE = "results.phrase";

    private static final String HEADER_IMAGE = "/images/header.png";

    private static final float FONT_SIZE_MAIN = 16;

    private static final float FONT_SIZE_GIFT_RECEIVER = 20;

    private static final float IMAGE_SCALE_PERCENTAGE = 30;

    private static final byte[] NO_OWNER_PASSWORD = {};

    private final Image header;

    private final String phrase;

    private final BaseFont phraseFont;

    private final BaseFont nameFont;

    public PdfGiverAssignmentWriter(final I18nBundleProvider provider) {
        try {
            this.header = Image.getInstance(PdfGiverAssignmentWriter.class.getResource(HEADER_IMAGE));
            this.phrase = provider.bundle().getString(KEY_PHRASE);
            this.phraseFont = PdfFontTool.phraseFont();
            this.nameFont = PdfFontTool.nameFont();
        } catch (final IOException e) {
            throw new SantaException("Unable to load PDF resources", e);
        }
    }

    @Override
    public void writeGiverAssignment(final String name, final GiverAssignment assignment, final OutputStream out, final String password) {
        try (Document document = new Document(PageSize.A5)) {
            handleMetaData(out, password, document);

            header.setAlignment(Element.ALIGN_CENTER);
            header.scalePercent(IMAGE_SCALE_PERCENTAGE);

            document.open();
            document.add(header);
            addParagraph(document, assignment.from().name(), FONT_SIZE_MAIN, nameFont, Color.BLACK);
            addParagraph(document, phrase, FONT_SIZE_MAIN, phraseFont, Color.BLACK);
            addParagraph(document, assignment.to().name(), FONT_SIZE_GIFT_RECEIVER, nameFont, Color.RED);
        } catch (Exception e) {
            String message = "Unable to create PDF '%s'"
                .formatted(name);

            throw new SantaException(message, e);
        }
    }

    private void handleMetaData(final OutputStream out, final String password, final Document document) {
        PdfWriter writer = PdfWriter.getInstance(document, out);

        if (StringUtils.isNotBlank(password)) {
            String userPassword = AccentTool.joinAccents(password);
            byte[] userBytes = userPassword.getBytes(CoreConstants.CHARSET);
            byte[] ownerBytes = ownerPasswordForPreview(userPassword);

            writer.setEncryption(userBytes, ownerBytes, PdfWriter.ALLOW_PRINTING, PdfWriter.ENCRYPTION_AES_256_V3);
        }
        writer.createXmpMetadata();
    }

    private byte[] ownerPasswordForPreview(final String userPassword) {
        String splitPassword = AccentTool.splitAccents(userPassword);

        if (splitPassword.equals(userPassword)) {
            return NO_OWNER_PASSWORD;
        } else {
            return splitPassword.getBytes(CoreConstants.CHARSET);
        }
    }

    private void addParagraph(final Document document, final String text, final float size, final BaseFont baseFont, final Color colour) {
        Font font = new Font(baseFont, size, Font.NORMAL, colour);
        Paragraph paragraph = new Paragraph(AccentTool.joinAccents(text), font);

        paragraph.setAlignment(Element.ALIGN_CENTER);

        document.add(paragraph);
    }

    @Override
    public String getFormatSuffix() {
        return FORMAT_SUFFIX;
    }
}
