/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.session;

import io.github.santulator.core.CoreConstants;
import io.github.santulator.core.SantaException;

import java.nio.file.Path;

public final class FileNameTool {
    public static final String SESSION_SUFFIX = ".santa";

    private FileNameTool() {
        // Prevent instantiation - all methods are static
    }

    public static Path ensureSessionFileHasSuffix(final Path file) {
        return ensureFileHasSuffix(file, SESSION_SUFFIX);
    }

    private static Path ensureFileHasSuffix(final Path file, final String suffix) {
        String filename = filename(file);

        if (filename.contains(".")) {
            return file;
        } else {
            return file.resolveSibling(filename + suffix);
        }
    }

    public static boolean isSessionFile(final Path file) {
        return filename(file).toLowerCase(CoreConstants.LOCALE).endsWith(SESSION_SUFFIX);
    }

    public static String filename(final Path file) {
        Path fileName = file.getFileName();

        if (fileName == null) {
            throw new SantaException("Empty file path");
        } else {
            return fileName.toString();
        }
    }
}
