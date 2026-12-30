/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.gui.main;

import io.github.santulator.gui.dialogues.DirectoryDialogueImpl;
import io.github.santulator.gui.dialogues.FileDialogue;
import io.github.santulator.gui.dialogues.FileDialogueFactory;
import io.github.santulator.gui.dialogues.FileDialogueImpl;
import io.github.santulator.gui.dialogues.FileDialogueType;
import io.github.santulator.gui.dialogues.FileFormatType;
import io.github.santulator.gui.i18n.I18nManager;
import io.github.santulator.gui.settings.SettingsManager;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import static io.github.santulator.gui.dialogues.FileDialogueType.IMPORT_SESSION;
import static io.github.santulator.gui.dialogues.FileDialogueType.OPEN_SESSION;
import static io.github.santulator.gui.dialogues.FileDialogueType.RUN_DRAW;
import static io.github.santulator.gui.dialogues.FileDialogueType.SAVE_SESSION;
import static io.github.santulator.gui.dialogues.FileFormatType.DRAW;

@Singleton
public class FileDialogueFactoryImpl implements FileDialogueFactory {
    private final I18nManager i18nManager;

    private final SettingsManager settingsManager;

    @Inject
    public FileDialogueFactoryImpl(final I18nManager i18nManager, final SettingsManager settingsManager) {
        this.i18nManager = i18nManager;
        this.settingsManager = settingsManager;
    }

    @Override
    public FileDialogue create(final FileDialogueType type, final Window window) {
        return switch (type) {
            case OPEN_SESSION -> createOpenSessionDialogue(window);
            case IMPORT_SESSION -> createImportSessionDialogue(window);
            case SAVE_SESSION -> createSaveSessionDialogue(window);
            case RUN_DRAW -> createRunDrawDialogue(window);
        };
    }

    private FileDialogue createOpenSessionDialogue(final Window window) {
        return new FileDialogueImpl(
            i18nManager, OPEN_SESSION, window, settingsManager, FileFormatType.TYPES_SESSIONS, FileChooser::showOpenDialog, SettingsManager::getSessionsPath, SettingsManager::setSessionsPath);
    }

    private FileDialogue createImportSessionDialogue(final Window window) {
        return new FileDialogueImpl(
            i18nManager, IMPORT_SESSION, window, settingsManager, FileFormatType.TYPES_IMPORTS, FileChooser::showOpenDialog, SettingsManager::getImportPath, SettingsManager::setImportPath);
    }

    private FileDialogue createSaveSessionDialogue(final Window window) {
        return new FileDialogueImpl(
            i18nManager, SAVE_SESSION, window, settingsManager, FileFormatType.TYPES_SESSIONS, FileChooser::showSaveDialog, SettingsManager::getSessionsPath, SettingsManager::setSessionsPath);
    }

    private FileDialogue createRunDrawDialogue(final Window window) {
        return new DirectoryDialogueImpl(
            i18nManager, RUN_DRAW, DRAW, window, settingsManager, SettingsManager::getDrawPath, SettingsManager::setDrawPath);
    }
}
