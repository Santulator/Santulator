/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.writer;

import io.github.santulator.core.I18nBundleProvider;
import io.github.santulator.model.DrawSelection;
import io.github.santulator.model.GiverAssignment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DrawSelectionWriterTest {
    private static final String PERSON_ALBERT = "Albert";

    private static final String PERSON_BERYL = "Beryl";

    private static final String PASSWORD = "password";

    private final I18nBundleProvider bundleProvider = new TestBundleProvider();

    private final DrawSelectionWriter target = new DrawSelectionWriterImpl(bundleProvider);

    @TempDir
    private Path directory;

    private Path selectionDirectory;

    @BeforeEach
    public void setUp() {
        selectionDirectory = directory.resolve("selection");
    }

    @Test
    public void testWrite() throws Exception {
        DrawSelection selection = selection();
        AtomicInteger callCount = new AtomicInteger();

        target.writeDrawSelection(selection, selectionDirectory, PASSWORD, callCount::incrementAndGet);
        validateFile(PERSON_ALBERT);
        validateFile(PERSON_BERYL);
        assertEquals(2, callCount.get());
    }

    private DrawSelection selection() {
        List<GiverAssignment> givers = List.of(
            WriterTestTool.assignment(PERSON_ALBERT, "Carla"),
            WriterTestTool.assignment(PERSON_BERYL, "David")
        );

        return new DrawSelection(givers);
    }

    private void validateFile(final String person) throws IOException {
        String name = person + PdfGiverAssignmentWriter.FORMAT_SUFFIX;
        Path file = selectionDirectory.resolve(name);
        long size = Files.size(file);

        assertTrue(size > 0, file + " file");
    }
}
