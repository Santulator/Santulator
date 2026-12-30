package io.github.santulator.gui.dialogues;

import io.github.santulator.gui.i18n.I18nManager;
import io.github.santulator.gui.i18n.I18nManagerImpl;
import io.github.santulator.gui.settings.SettingsManager;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.BiFunction;

import static io.github.santulator.gui.dialogues.FileDialogueType.IMPORT_SESSION;
import static io.github.santulator.gui.dialogues.FileFormatType.TYPES_IMPORTS;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FileDialogueImplTest {
    private final I18nManager i18nManager = new I18nManagerImpl();

    @TempDir
    private Path directory;

    @Mock
    private SettingsManager settingsManager;

    @Mock
    private Window window;

    private Path file;

    @BeforeEach
    public void setUp() {
        file = directory.resolve("words.xlsx");
        when(settingsManager.getImportPath()).thenReturn(directory);
    }

    @Test
    public void testFileChosen() {
        Optional<Path> actual = chooseFile((chooser, _) -> chooseSpreadsheet(chooser));

        assertAll(
            () -> assertEquals(Optional.of(file), actual, "Chosen file"),
            () -> verify(settingsManager).setImportPath(directory)
        );
    }

    @Test
    public void testCancelled() {
        Optional<Path> actual = chooseFile((_, _) -> null);

        assertAll(
            () -> assertEquals(Optional.empty(), actual, "No file"),
            () -> verify(settingsManager, never()).setImportPath(any())
        );
    }

    private Optional<Path> chooseFile(final BiFunction<FileChooser, Window, File> openFunction) {
        FileDialogue target = new FileDialogueImpl(
            i18nManager, IMPORT_SESSION, window, settingsManager, TYPES_IMPORTS, openFunction, SettingsManager::getImportPath, SettingsManager::setImportPath);

        return target.chooseFile();
    }

    private File chooseSpreadsheet(final FileChooser chooser) {
        chooser.setSelectedExtensionFilter(chooser.getExtensionFilters().getLast());

        return file.toFile();
    }
}
