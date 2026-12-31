/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.gui.dialogues;

import io.github.santulator.gui.i18n.I18nKey;
import io.github.santulator.gui.i18n.I18nManager;
import io.github.santulator.session.FileNameTool;
import javafx.stage.FileChooser.ExtensionFilter;

import java.util.List;

public enum FileFormatType {
    SESSION(I18nKey.FILE_TYPE_SESSION, "*" + FileNameTool.SESSION_SUFFIX),
    SPREADSHEET(I18nKey.FILE_TYPE_SPREADSHEET, "*.xls", "*.xlsx");

    public static final List<FileFormatType> TYPES_SESSIONS = List.of(SESSION);

    public static final List<FileFormatType> TYPES_IMPORTS = List.of(SPREADSHEET);

    private final I18nKey descriptionKey;

    private final List<String> extensions;

    FileFormatType(final I18nKey descriptionKey, final String... extensions) {
        this.descriptionKey = descriptionKey;
        this.extensions = List.of(extensions);
    }

    public ExtensionFilter buildFilter(final I18nManager i18nManager) {
        return new ExtensionFilter(i18nManager.text(descriptionKey), extensions);
    }
}
