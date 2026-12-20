package io.github.santulator.gui.main;

import io.github.santulator.gui.dialogues.DirectoryDialogueImpl;
import io.github.santulator.gui.dialogues.FileDialogue;
import io.github.santulator.gui.dialogues.FileDialogueImpl;
import io.github.santulator.gui.dialogues.FileDialogueType;
import io.github.santulator.gui.i18n.I18nManager;
import io.github.santulator.gui.i18n.I18nManagerImpl;
import io.github.santulator.gui.settings.SettingsManager;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.params.provider.EnumSource.Mode.EXCLUDE;

@ExtendWith(MockitoExtension.class)
public class FileDialogueFactoryImplTest {
    private final I18nManager i18nManager = new I18nManagerImpl();

    @Mock
    private SettingsManager settingsManager;

    @Mock
    private Window window;

    private FileDialogueFactoryImpl target;

    @BeforeEach
    public void setUp() {
        target = new FileDialogueFactoryImpl(i18nManager, settingsManager);
    }

    @ParameterizedTest
    @EnumSource(value = FileDialogueType.class, names = "RUN_DRAW", mode = EXCLUDE)
    public void testCreateFileDialogue(final FileDialogueType type) {
        FileDialogue dialogue = target.create(type, window);

        assertInstanceOf(FileDialogueImpl.class, dialogue);
    }

    @Test
    public void testCreateRunDraw() {
        FileDialogue dialogue = target.create(FileDialogueType.RUN_DRAW, window);

        assertInstanceOf(DirectoryDialogueImpl.class, dialogue);
    }
}
