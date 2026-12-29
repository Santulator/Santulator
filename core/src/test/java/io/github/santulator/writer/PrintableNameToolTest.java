package io.github.santulator.writer;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PrintableNameToolTest {
    @ParameterizedTest
    @ValueSource(strings = {"Fiona Griffiths", "O’Brien", "Łukasz Żak", "Γιώργος", "Дмитрий", "Jose\u0301", "Zoë\u2060", "Zoë ♥\uFE0F", "Zoë\nMüller"})
    public void testPrintable(final String name) {
        assertEquals("", PrintableNameTool.findUnprintable(name));
    }

    @ParameterizedTest(name = "{0} has {1}")
    @CsvSource(delimiter = '|', textBlock = """
    王小明     | 王小明
    Li 王      | 王
    さくら さくら | さくら
    דוד       | דו
    Zoë 🎅🏽   | 🎅🏽
    """)
    public void testUnprintable(final String name, final String expected) {
        assertEquals(expected, PrintableNameTool.findUnprintable(name));
    }
}
