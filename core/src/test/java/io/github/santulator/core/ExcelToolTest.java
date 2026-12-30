/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

import static io.github.santulator.test.core.TestResourceTool.resourcePath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ExcelToolTest {
    private static final String PATH_PREFIX = "spreadsheets/";

    public static final String FILE_UNREADABLE = PATH_PREFIX + "unreadable.xls";

    public static final String FILE_ZERO_BYTES = PATH_PREFIX + "zero-bytes.xls";

    public static final String FILE_EMPTY = PATH_PREFIX + "empty.xls";

    public static final String FILE_TEST = PATH_PREFIX + "test.xls";

    private static final String FILE_TEST_XLSX = PATH_PREFIX + "test.xlsx";

    private static final String FILE_FORMULA = PATH_PREFIX + "formula.xls";

    private static final String FILE_FORMULA_XLSX = PATH_PREFIX + "formula.xlsx";

    private static final String[][] EXPECTED_CONTENT_ARRAY = {
        {null, "B1"},
        {"A1", "B2", "C3"},
        {"A4", "B4"}
    };

    private static final List<List<String>> EXPECTED_CONTENT = Arrays.stream(EXPECTED_CONTENT_ARRAY)
        .map(Arrays::asList)
        .toList();

    private static final List<List<String>> EXPECTED_FORMULA = List.of(List.of("Ann", "Lee", "Ann Lee"));

    @Test
    public void testUnreadable() {
        assertThrows(SantaException.class, () -> load(FILE_UNREADABLE));
    }

    @Test
    public void testZeroBytes() {
        assertThrows(SantaException.class, () -> load(FILE_ZERO_BYTES));
    }

    @Test
    public void testEmpty() throws Exception {
        List<List<String>> content = load(FILE_EMPTY);

        assertTrue(content.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {FILE_TEST, FILE_TEST_XLSX})
    public void testContent(final String name) throws Exception {
        List<List<String>> content = load(name);

        assertEquals(EXPECTED_CONTENT, content);
    }

    @ParameterizedTest
    @ValueSource(strings = {FILE_FORMULA, FILE_FORMULA_XLSX})
    public void testFormula(final String name) throws Exception {
        List<List<String>> content = load(name);

        assertEquals(EXPECTED_FORMULA, content);
    }

    private List<List<String>> load(final String name) throws IOException {
        try (InputStream in = Files.newInputStream(resourcePath(name))) {
            return ExcelTool.readContent(name, in);
        }
    }
}
