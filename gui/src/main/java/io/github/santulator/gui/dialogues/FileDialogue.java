/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.gui.dialogues;

import java.nio.file.Path;
import java.util.Optional;

public interface FileDialogue {
    Optional<Path> chooseFile();
}
