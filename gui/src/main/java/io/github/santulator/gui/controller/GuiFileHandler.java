/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.gui.controller;

import io.github.santulator.gui.common.GuiTaskHandler;
import io.github.santulator.gui.dialogues.DialogueTool;
import io.github.santulator.gui.dialogues.FileDialogue;
import io.github.santulator.gui.dialogues.FileDialogueFactory;
import io.github.santulator.gui.dialogues.FileDialogueType;
import io.github.santulator.gui.dialogues.UnsavedChangesDialogue;
import io.github.santulator.gui.model.MainModel;
import io.github.santulator.gui.model.SessionModel;
import io.github.santulator.gui.services.SessionModelTool;
import io.github.santulator.gui.status.GuiTask;
import io.github.santulator.gui.status.StatusManager;
import io.github.santulator.model.ParticipantState;
import io.github.santulator.model.SessionState;
import io.github.santulator.session.FileNameTool;
import io.github.santulator.session.SessionImporter;
import io.github.santulator.session.SessionSerialiser;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;

@Singleton
public class GuiFileHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GuiFileHandler.class);

    private final FileDialogueFactory fileDialogueFactory;

    private final SessionSerialiser sessionSerialiser;

    private final SessionImporter sessionImporter;

    private final StatusManager statusManager;

    private final MainModel model;

    private final SessionStateHandler sessionStateHandler;

    private final GuiTaskHandler guiTaskHandler;

    private final SessionModelTool sessionModelTool;

    private final DialogueTool dialogueTool;

    private Stage stage;

    @Inject
    public GuiFileHandler(final FileDialogueFactory fileDialogueFactory, final SessionSerialiser sessionSerialiser, final SessionImporter sessionImporter,
        final StatusManager statusManager, final MainModel model, final SessionStateHandler sessionStateHandler, final GuiTaskHandler guiTaskHandler,
        final SessionModelTool sessionModelTool, final DialogueTool dialogueTool) {
        this.fileDialogueFactory = fileDialogueFactory;
        this.sessionSerialiser = sessionSerialiser;
        this.sessionImporter = sessionImporter;
        this.statusManager = statusManager;
        this.model = model;
        this.sessionStateHandler = sessionStateHandler;
        this.guiTaskHandler = guiTaskHandler;
        this.sessionModelTool = sessionModelTool;
        this.dialogueTool = dialogueTool;
    }

    public void initialise(final Stage stage) {
        this.stage = stage;
    }

    public void handleOpenSession() {
        if (statusManager.beginOpenSession()) {
            guiTaskHandler.pauseThenExecuteOnGuiThread(this::processOpenSession);
        }
    }

    public void handleOpenSession(final Path file) {
        if (statusManager.beginOpenSession()) {
            guiTaskHandler.pauseThenExecuteOnGuiThread(() -> processOpenSession(file));
        }
    }

    private void processOpenSession() {
        Path file = checkUnsavedChangesAndChooseFile(FileDialogueType.OPEN_SESSION);

        processOpenSession(file);
    }

    private void processOpenSession(final Path file) {
        if (file == null) {
            statusManager.completeAction();
        } else {
            statusManager.performAction(file);
            LOG.info("Opening session file '{}'", file);

            GuiTask<SessionModel> task = new GuiTask<>(
                guiTaskHandler,
                statusManager,
                () -> readSession(file),
                this::finishOpen,
                e -> dialogueTool.errorOnOpen(file, e));

            guiTaskHandler.executeInBackground(task);
        }
    }

    private SessionModel readSession(final Path file) {
        SessionState state = sessionSerialiser.read(file);

        return sessionModelTool.buildGuiModel(state, file);
    }

    private void finishOpen(final SessionModel sessionModel) {
        sessionStateHandler.addSession(sessionModel);
        model.replaceSessionModel(sessionModel);
    }

    public void handleImportSession() {
        if (statusManager.beginImportSession()) {
            guiTaskHandler.pauseThenExecuteOnGuiThread(this::processImportSession);
        }
    }

    private void processImportSession() {
        Path file = checkUnsavedChangesAndChooseFile(FileDialogueType.IMPORT_SESSION);

        processImportSession(file);
    }

    private void processImportSession(final Path file) {
        if (file == null) {
            statusManager.completeAction();
        } else {
            statusManager.performAction(file);
            LOG.info("Importing session from file '{}'", file);

            GuiTask<SessionModel> task = new GuiTask<>(
                guiTaskHandler,
                statusManager,
                () -> importSession(file),
                this::finishOpen,
                e -> dialogueTool.errorOnImportSession(file, e));

            guiTaskHandler.executeInBackground(task);
        }
    }

    private SessionModel importSession(final Path file) {
        List<ParticipantState> participants = sessionImporter.importParticipants(file);

        return sessionModelTool.buildGuiModel(participants);
    }

    public void handleNewSession() {
        if (statusManager.beginNewSession()) {
            guiTaskHandler.pauseThenExecuteOnGuiThread(this::processNewSession);
        }
    }

    private void processNewSession() {
        try {
            if (unsavedChangesCheck()) {
                LOG.info("New session started");
                finishNew();
                statusManager.markSuccess();
            }
        } finally {
            statusManager.completeAction();
        }
    }

    private void finishNew() {
        SessionModel sessionModel = sessionStateHandler.addSession();

        model.replaceSessionModel(sessionModel);
    }

    public void handleSave() {
        if (model.hasSessionFile()) {
            if (statusManager.beginSaveSession()) {
                guiTaskHandler.pauseThenExecuteOnGuiThread(this::processSave);
            }
        } else {
            handleSaveAs();
        }
    }

    public void handleSaveAs() {
        if (statusManager.beginSaveSession()) {
            guiTaskHandler.pauseThenExecuteOnGuiThread(this::processSaveAs);
        }
    }

    private void processSaveAs() {
        Path file = chooseFile(FileDialogueType.SAVE_SESSION);

        if (file == null) {
            statusManager.completeAction();
        } else {
            file = FileNameTool.ensureSessionFileHasSuffix(file);
            model.setSessionFile(file);
            processSave();
        }
    }

    private void processSave() {
        Path file = model.getSessionFile();

        statusManager.performAction(file);
        LOG.info("Saving file '{}'", file);

        SessionState sessionState = buildSessionState();
        GuiTask<Boolean> task = new GuiTask<>(
            guiTaskHandler,
            statusManager,
            () -> saveFile(file, sessionState),
            _ -> model.setChangesSaved(true),
            e -> dialogueTool.errorOnSave(file, e)
        );

        guiTaskHandler.executeInBackground(task);
    }

    private boolean saveFile(final Path file, final SessionState sessionState) {
        sessionSerialiser.write(file, sessionState);

        return true;
    }

    private Path checkUnsavedChangesAndChooseFile(final FileDialogueType type) {
        if (unsavedChangesCheck()) {
            return chooseFile(type);
        } else {
            return null;
        }
    }

    private Path chooseFile(final FileDialogueType type) {
        FileDialogue dialogue = fileDialogueFactory.create(type, stage);

        dialogue.showChooser();
        if (dialogue.isFileSelected()) {
            return dialogue.getSelectedFile();
        } else {
            return null;
        }
    }

    public boolean unsavedChangesCheck() {
        if (model.isChangesSaved()) {
            return true;
        } else {
            UnsavedChangesDialogue dialogue = dialogueTool.unsavedChangesDialogue(model.getSessionFile());

            dialogue.showDialogue();

            return switch (dialogue.getUserResponse()) {
                case SAVE -> saveChanges();
                case DISCARD -> true;
                case CANCEL -> false;
            };
        }
    }

    private boolean saveChanges() {
        if (model.hasSessionFile()) {
            saveChangesInternal();

            return true;
        } else {
            return saveChangesAs();
        }
    }

    private boolean saveChangesAs() {
        Path file = chooseFile(FileDialogueType.SAVE_SESSION);

        if (file == null) {
            return false;
        } else {
            file = FileNameTool.ensureSessionFileHasSuffix(file);

            model.setSessionFile(file);

            return saveChangesInternal();
        }
    }

    private boolean saveChangesInternal() {
        Path file = model.getSessionFile();

        try {
            LOG.info("Saving file '{}'", file);
            sessionSerialiser.write(file, buildSessionState());
            model.setChangesSaved(true);

            return true;
        } catch (final RuntimeException e) {
            dialogueTool.errorOnSave(file, e);

            return false;
        }
    }

    private SessionState buildSessionState() {
        SessionModel sessionModel = model.getSessionModel();

        return sessionModelTool.buildFileModel(sessionModel);
    }
}
