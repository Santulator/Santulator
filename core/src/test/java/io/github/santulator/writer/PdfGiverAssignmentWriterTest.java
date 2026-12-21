/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.writer;

import io.github.santulator.core.I18nBundleProvider;
import io.github.santulator.model.GiverAssignment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class PdfGiverAssignmentWriterTest {
    private final I18nBundleProvider bundleProvider = new TestBundleProvider();

    private final GiverAssignmentWriter target = new PdfGiverAssignmentWriter(bundleProvider);

    private Path file;

    @TempDir
    private Path directory;

    @BeforeEach
    public void setUp() {
        file = directory.resolve("test.pdf");
    }

    @Test
    public void testWrite() throws Exception {
        try (OutputStream out = Files.newOutputStream(file)) {
            GiverAssignment assignment = WriterTestTool.assignment("Albert", "Beryl");

            target.writeGiverAssignment(file.toString(), assignment, out, "secret");
            assertTrue(Files.size(file) > 0, "Output");
        }
    }
}
