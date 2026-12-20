/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.gui.settings;

import io.github.santulator.core.SantaException;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.SystemUtils;

import java.nio.file.Path;

public final class SettingsPathTool {
    private static final String SANTULATOR = "Santulator";

    private SettingsPathTool() {
        // Prevent instantiation - all methods are static
    }

    public static Path obtainSettingsFilePath(final String filename) {
        if (SystemUtils.IS_OS_WINDOWS && StringUtils.isNotBlank(getWindowsAppHome())) {
            return Path.of(getWindowsAppHome(), SANTULATOR, filename);
        } else if (SystemUtils.IS_OS_MAC_OSX) {
            return Path.of(getUserHome(), "Library", SANTULATOR, filename);
        } else {
            return Path.of(getUserHome(), ".Santulator", filename);
        }
    }

    private static String getUserHome() {
        String home = System.getProperty("user.home");

        if (StringUtils.isBlank(home)) {
            throw new SantaException("Unable to find user home directory");
        } else {
            return home;
        }
    }

    private static String getWindowsAppHome() {
        return System.getenv("APPDATA");
    }
}
