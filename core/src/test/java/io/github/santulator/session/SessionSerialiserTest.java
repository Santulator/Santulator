/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.session;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.santulator.core.SantaException;
import io.github.santulator.model.ParticipantRole;
import io.github.santulator.model.ParticipantState;
import io.github.santulator.model.SessionState;
import io.github.santulator.test.core.TestFileManager;
import io.github.santulator.test.session.TestSessionStateTool;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SessionSerialiserTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String SIMPLE_JSON = """
        {
          "formatName": "santulator",
          "formatVersion": 1,
          "drawName": "My Draw",
          "password": "Secret",
          "participants": [
            {
              "name": "Albert",
              "role": "GIVER",
              "exclusions": ["Beryl", "Carla"]
            },
            {
              "name": "Beryl",
              "role": "BOTH",
              "exclusions": []
            }
          ]
        }
        """;

    private static final String NO_EXCLUSIONS_JSON = """
        {
          "participants": [
            {
              "name": "Albert",
              "role": "GIVER"
            }
          ]
        }
        """;

    private TestFileManager files;

    private Path file;

    private final SessionState state1 = TestSessionStateTool.buildFullState("State 1");

    private final SessionState state2 = TestSessionStateTool.buildFullState("State 2");

    private final SessionSerialiser target = new SessionSerialiserImpl();

    @BeforeEach
    public void setUp() throws Exception {
        files = new TestFileManager(getClass());
        file = files.addFile("file.json");
    }

    @AfterEach
    public void tearDown() throws Exception {
        files.cleanup();
    }

    @Test
    public void testNonexistentFile() {
        Path missingFile = Path.of("does-not-exist.json");

        assertThrows(SantaException.class, () -> target.read(missingFile));
    }

    @Test
    public void testEmptyFile() throws Exception {
        Files.createFile(file);

        assertThrows(SantaException.class, () -> target.read(file));
    }

    @Test
    public void testInvalidFile() throws Exception {
        Files.write(file, List.of("unreadable"));

        assertThrows(SantaException.class, () -> target.read(file));
    }

    @Test
    public void testSameState() {
        SessionState read = writeAndReadBackState1();

        assertEquals(state1, read, "Same state");
    }

    @Test
    public void testDifferentState() {
        SessionState read = writeAndReadBackState1();

        assertNotEquals(state2, read, "Different state");
    }

    @Test
    public void testSavedFormat() throws Exception {
        JsonNode expected = MAPPER.readTree(SIMPLE_JSON);

        target.write(file, buildSimpleState());

        JsonNode actual = MAPPER.readTree(file.toFile());

        assertEquals(expected, actual, "Saved format");
    }

    @Test
    public void testMissingExclusions() throws Exception {
        List<ParticipantState> expected = List.of(new ParticipantState("Albert", ParticipantRole.GIVER));

        Files.writeString(file, NO_EXCLUSIONS_JSON);

        assertEquals(expected, target.read(file).getParticipants(), "Participants");
    }

    private SessionState buildSimpleState() {
        SessionState state = new SessionState();

        state.setDrawName("My Draw");
        state.setPassword("Secret");
        state.setParticipants(List.of(
            new ParticipantState("Albert", ParticipantRole.GIVER, "Beryl", "Carla"),
            new ParticipantState("Beryl", ParticipantRole.BOTH)
        ));

        return state;
    }

    private SessionState writeAndReadBackState1() {
        target.write(file, state1);

        return target.read(file);
    }
}
