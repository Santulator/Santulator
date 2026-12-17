package io.github.santulator.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.santulator.model.ModelTestConstants.EDITH;
import static io.github.santulator.model.ModelTestConstants.FRED;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class DrawSelectionTest {
    @Test
    public void testToString() {
        DrawSelection selection = new DrawSelection(List.of(new GiverAssignment(EDITH, FRED)));

        assertEquals("DRAW SELECTION\nEdith -> Fred", selection.toString(), "Text");
    }
}
