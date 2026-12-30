/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.session;

import io.github.santulator.core.SantaException;
import io.github.santulator.model.ParticipantRole;
import io.github.santulator.model.ParticipantState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.santulator.core.ExcelToolTest.FILE_EMPTY;
import static io.github.santulator.core.ExcelToolTest.FILE_TEST;
import static io.github.santulator.core.ExcelToolTest.FILE_UNREADABLE;
import static io.github.santulator.core.ExcelToolTest.FILE_ZERO_BYTES;
import static io.github.santulator.test.core.TestResourceTool.resourcePath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SessionImporterTest {
    private final List<ParticipantState> expectedContent = List.of(
        new ParticipantState("A1", ParticipantRole.BOTH),
        new ParticipantState("A4", ParticipantRole.BOTH)
    );

    private final
    SessionImporter target = new SessionImporterImpl();

    @Test
    public void testUnreadable() {
        assertThrows(SantaException.class, () -> load(FILE_UNREADABLE));
    }

    @Test
    public void testZeroBytes() {
        assertThrows(SantaException.class, () -> load(FILE_ZERO_BYTES));
    }

    @Test
    public void testEmpty() {
        assertThrows(SantaException.class, () -> load(FILE_EMPTY));
    }

    @Test
    public void testContent() {
        List<ParticipantState> content = load(FILE_TEST);

        assertEquals(expectedContent, content);
    }

    private List<ParticipantState> load(final String name) {
        return target.importParticipants(resourcePath(name));
    }
}
