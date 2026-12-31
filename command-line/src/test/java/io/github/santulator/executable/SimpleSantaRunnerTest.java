package io.github.santulator.executable;

import io.github.santulator.core.SantaException;
import io.github.santulator.engine.DrawService;
import io.github.santulator.engine.DrawServiceImpl;
import io.github.santulator.model.DrawRequirements;
import io.github.santulator.model.DrawSelection;
import io.github.santulator.model.Person;
import io.github.santulator.reader.RequirementsReader;
import io.github.santulator.writer.DrawSelectionWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("PMD.UnitTestContainsTooManyAsserts") // The assertions check one failed run
public class SimpleSantaRunnerTest {
    private static final String PASSWORD = "christmas";

    private final DrawService drawService = new DrawServiceImpl();

    @Mock
    private RequirementsReader reader;

    @Mock
    private DrawSelectionWriter writer;

    @TempDir
    private Path directory;

    private Path input;

    private SimpleSantaRunner target;

    @BeforeEach
    public void setUp() throws Exception {
        input = Files.createFile(directory.resolve("input.xls"));
        target = new SimpleSantaRunnerImpl(reader, drawService, writer, new CommandLineBundleProvider(Locale.UK));
    }

    @Test
    public void testRun() {
        readNames("Łukasz Żak", "Дмитрий");
        target.run(input, directory);
        verify(writer).writeDrawSelection(any(DrawSelection.class), eq(directory), eq(PASSWORD), any(Runnable.class));
    }

    @Test
    public void testUnprintableNames() {
        readNames("Zoë 🎅", "Albert", "Li 王");

        SantaException e = assertThrows(SantaException.class, () -> target.run(input, directory));

        assertEquals("Unable to print these names properly: Li 王, Zoë 🎅", e.getMessage());
        verifyNoInteractions(writer);
    }

    private void readNames(final String... names) {
        List<Person> participants = Stream.of(names)
            .map(Person::new)
            .toList();

        when(reader.read(eq(input.toString()), any())).thenReturn(new DrawRequirements(participants, List.of()));
    }
}
