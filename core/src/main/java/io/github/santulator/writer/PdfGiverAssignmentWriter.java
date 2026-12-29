/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.writer;

import io.github.santulator.core.CoreConstants;
import io.github.santulator.core.I18nBundleProvider;
import io.github.santulator.core.SantaException;
import io.github.santulator.model.GiverAssignment;
import org.apache.commons.lang3.StringUtils;
import org.openpdf.text.*;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;

public class PdfGiverAssignmentWriter implements GiverAssignmentWriter {
    public static final String FORMAT_SUFFIX = ".pdf";

    private static final String KEY_PHRASE = "results.phrase";

    private static final String HEADER_IMAGE = "/images/header.png";

    private static final String FONT_ITALIC = "/fonts/LiberationSerif-Italic.ttf";

    private static final String FONT_BOLD_ITALIC = "/fonts/LiberationSerif-BoldItalic.ttf";

    private static final float FONT_SIZE_MAIN = 16;

    private static final float FONT_SIZE_GIFT_RECEIVER = 20;

    private static final float IMAGE_SCALE_PERCENTAGE = 30;

    private final Image header;

    private final String phrase;

    private final BaseFont italic;

    private final BaseFont boldItalic;

    public PdfGiverAssignmentWriter(final I18nBundleProvider provider) {
        try {
            this.header = Image.getInstance(PdfGiverAssignmentWriter.class.getResource(HEADER_IMAGE));
            this.phrase = provider.bundle().getString(KEY_PHRASE);
            this.italic = loadFont(FONT_ITALIC);
            this.boldItalic = loadFont(FONT_BOLD_ITALIC);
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
            addParagraph(document, assignment.from().name(), FONT_SIZE_MAIN, boldItalic, Color.BLACK);
            addParagraph(document, phrase, FONT_SIZE_MAIN, italic, Color.BLACK);
            addParagraph(document, assignment.to().name(), FONT_SIZE_GIFT_RECEIVER, boldItalic, Color.RED);
        } catch (Exception e) {
            String message = "Unable to create PDF '%s'"
                .formatted(name);

            throw new SantaException(message, e);
        }
    }

    private static BaseFont loadFont(final String path) throws IOException {
        return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
    }

    private void handleMetaData(final OutputStream out, final String password, final Document document) {
        PdfWriter writer = PdfWriter.getInstance(document, out);

        if (StringUtils.isNotBlank(password)) {
            byte[] bytes = password.getBytes(CoreConstants.CHARSET);

            writer.setEncryption(bytes, null, PdfWriter.ALLOW_PRINTING, PdfWriter.ENCRYPTION_AES_256_V3);
        }
        writer.createXmpMetadata();
    }

    private void addParagraph(final Document document, final String text, final float size, final BaseFont baseFont, final Color colour) {
        Font font = new Font(baseFont, size, Font.NORMAL, colour);
        Paragraph paragraph = new Paragraph(text, font);

        paragraph.setAlignment(Element.ALIGN_CENTER);

        document.add(paragraph);
    }

    @Override
    public String getFormatSuffix() {
        return FORMAT_SUFFIX;
    }
}
