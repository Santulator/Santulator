package io.github.santulator.gui.controller;

import io.github.santulator.gui.common.GuiTaskHandlerForTesting;
import io.github.santulator.gui.common.UnsavedResponse;
import io.github.santulator.gui.dialogues.DialogueTool;
import io.github.santulator.gui.dialogues.FileDialogue;
import io.github.santulator.gui.dialogues.FileDialogueFactory;
import io.github.santulator.gui.dialogues.FileDialogueType;
import io.github.santulator.gui.dialogues.UnsavedChangesDialogue;
import io.github.santulator.gui.i18n.I18nManagerImpl;
import io.github.santulator.gui.model.MainModel;
import io.github.santulator.gui.model.SessionModel;
import io.github.santulator.gui.services.SessionModelTool;
import io.github.santulator.gui.status.StatusManager;
import io.github.santulator.model.SessionState;
import io.github.santulator.session.SessionSerialiser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.util.Optional;

import static io.github.santulator.gui.dialogues.FileDialogueType.IMPORT_SESSION;
import static io.github.santulator.gui.dialogues.FileDialogueType.OPEN_SESSION;
import static io.github.santulator.gui.dialogues.FileDialogueType.SAVE_SESSION;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GuiFileHandlerTest {
    private static final Path CHOSEN_FILE = Path.of("chosen");

    private static final Path SESSION_FILE = Path.of("chosen.santa");

    private final SessionModel sessionModel = new SessionModel(new I18nManagerImpl());

    private final SessionState sessionState = new SessionState();

    @Mock
    private FileDialogueFactory fileDialogueFactory;

    @Mock
    private FileDialogue fileDialogue;

    @Mock
    private StatusManager statusManager;

    @Mock
    private DialogueTool dialogueTool;

    @Mock
    private UnsavedChangesDialogue unsavedChangesDialogue;

    @Mock
    private SessionSerialiser sessionSerialiser;

    @Mock
    private SessionModelTool sessionModelTool;

    @Spy
    private MainModel model;

    @Spy
    private GuiTaskHandlerForTesting guiTaskHandler;

    @InjectMocks
    private GuiFileHandler target;

    @Test
    public void testOpenCancelled() {
        when(statusManager.beginOpenSession()).thenReturn(true);

        validateCancelled(OPEN_SESSION, target::handleOpenSession);
    }

    @Test
    public void testImportCancelled() {
        when(statusManager.beginImportSession()).thenReturn(true);

        validateCancelled(IMPORT_SESSION, target::handleImportSession);
    }

    @Test
    public void testSaveUntitledCancelled() {
        when(statusManager.beginSaveSession()).thenReturn(true);

        validateCancelled(SAVE_SESSION, target::handleSave);
    }

    @Test
    public void testSaveAsCancelled() {
        when(statusManager.beginSaveSession()).thenReturn(true);

        validateCancelled(SAVE_SESSION, target::handleSaveAs);
    }

    @Test
    public void testSaveExistingFile() {
        model.setSessionFile(SESSION_FILE);
        when(statusManager.beginSaveSession()).thenReturn(true);
        doNothing().when(guiTaskHandler).executeInBackground(any());

        target.handleSave();

        assertAll(
            () -> verify(statusManager).performAction(SESSION_FILE),
            () -> verify(guiTaskHandler).executeInBackground(any()),
            () -> verifyNoInteractions(fileDialogueFactory)
        );
    }

    @Test
    public void testOpenUnsavedCancelled() {
        setUpNamed(UnsavedResponse.CANCEL);
        when(statusManager.beginOpenSession()).thenReturn(true);

        target.handleOpenSession();

        assertAll(
            () -> verify(statusManager).completeAction(),
            () -> verifyNoInteractions(fileDialogueFactory)
        );
    }

    @Test
    public void testUnsavedUntitledSaved() {
        setUpSessionState();
        setUpUntitled();
        setUpFileDialogue(SAVE_SESSION, Optional.of(CHOSEN_FILE));

        boolean isContinued = target.unsavedChangesCheck();

        assertAll(
            () -> assertTrue(isContinued, "Continued"),
            () -> assertEquals(Optional.of(SESSION_FILE), model.getSessionFile(), "Session file"),
            () -> assertTrue(model.isChangesSaved(), "Changes saved"),
            () -> verify(sessionSerialiser).write(SESSION_FILE, sessionState)
        );
    }

    @Test
    public void testUnsavedUntitledCancelled() {
        setUpUntitled();
        setUpFileDialogue(SAVE_SESSION, Optional.empty());

        boolean isContinued = target.unsavedChangesCheck();

        assertAll(
            () -> assertFalse(isContinued, "Stopped"),
            () -> assertEquals(Optional.empty(), model.getSessionFile(), "No session file"),
            () -> verifyNoInteractions(sessionSerialiser)
        );
    }

    @Test
    public void testUnsavedFileSaved() {
        setUpSessionState();
        setUpNamed(UnsavedResponse.SAVE);

        boolean isContinued = target.unsavedChangesCheck();

        assertAll(
            () -> assertTrue(isContinued, "Continued"),
            () -> verify(sessionSerialiser).write(SESSION_FILE, sessionState),
            () -> verifyNoInteractions(fileDialogueFactory)
        );
    }

    @Test
    public void testUnsavedFileCancelled() {
        setUpNamed(UnsavedResponse.CANCEL);

        boolean isContinued = target.unsavedChangesCheck();

        assertAll(
            () -> assertFalse(isContinued, "Stopped"),
            () -> verifyNoInteractions(sessionSerialiser)
        );
    }

    private void setUpSessionState() {
        model.initialise(sessionModel);
        when(sessionModelTool.buildFileModel(sessionModel)).thenReturn(sessionState);
    }

    private void setUpUntitled() {
        model.setChangesSaved(false);
        when(dialogueTool.untitledUnsavedChangesDialogue()).thenReturn(unsavedChangesDialogue);
        when(unsavedChangesDialogue.showDialogue()).thenReturn(UnsavedResponse.SAVE);
    }

    private void setUpNamed(final UnsavedResponse response) {
        model.setChangesSaved(false);
        model.setSessionFile(SESSION_FILE);
        when(dialogueTool.unsavedChangesDialogue(SESSION_FILE)).thenReturn(unsavedChangesDialogue);
        when(unsavedChangesDialogue.showDialogue()).thenReturn(response);
    }

    private void setUpFileDialogue(final FileDialogueType type, final Optional<Path> choice) {
        when(fileDialogueFactory.create(eq(type), any())).thenReturn(fileDialogue);
        when(fileDialogue.chooseFile()).thenReturn(choice);
    }

    private void validateCancelled(final FileDialogueType type, final Runnable action) {
        setUpFileDialogue(type, Optional.empty());

        action.run();

        assertAll(
            () -> verify(guiTaskHandler).pauseThenExecuteOnGuiThread(any()),
            () -> verify(statusManager).completeAction(),
            () -> verify(statusManager, never()).performAction(any()),
            () -> verifyNoInteractions(sessionSerialiser)
        );
    }
}
