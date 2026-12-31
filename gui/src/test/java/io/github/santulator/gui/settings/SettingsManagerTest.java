/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.gui.settings;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static io.github.santulator.gui.settings.SettingsManagerImpl.SETTINGS_JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SettingsManagerTest {
    private final Path home = Path.of(System.getProperty("user.home"));

    private final WindowSettings windowSettings = buildWindowSettings();

    @TempDir
    private Path directory;

    private Path settingsFile;

    private Path dummyPath;

    private SettingsManager target;

    @BeforeEach
    public void setUp() {
        settingsFile = directory.resolve(SETTINGS_JSON);
        dummyPath = directory.resolve("dummy");
        target = new SettingsManagerImpl(settingsFile);
    }

    @Test
    public void testGetDefaultSessionsPath() {
        validateGetDefaultPath(target::getSessionsPath);
    }

    @Test
    public void testUpdateSessionsPath() throws Exception {
        validateUpdatePath(target::getSessionsPath, target::setSessionsPath);
    }

    @Test
    public void testMissingSessionsPath() {
        validateMissingPath(target::getSessionsPath, target::setSessionsPath);
    }

    @Test
    public void testGetDefaultImportPath() {
        validateGetDefaultPath(target::getImportPath);
    }

    @Test
    public void testUpdateImportPath() throws Exception {
        validateUpdatePath(target::getImportPath, target::setImportPath);
    }

    @Test
    public void testMissingImportPath() {
        validateMissingPath(target::getImportPath, target::setImportPath);
    }

    @Test
    public void testGetDefaultDrawPath() {
        validateGetDefaultPath(target::getDrawPath);
    }

    @Test
    public void testUpdateDrawPath() throws Exception {
        validateUpdatePath(target::getDrawPath, target::setDrawPath);
    }

    @Test
    public void testMissingDrawPath() {
        validateMissingPath(target::getDrawPath, target::setDrawPath);
    }

    @Test
    public void testMissingWindowSettings() {
        validateEmpty(target::getWindowSettings);
    }

    @Test
    public void testUpdateWindowSettings() {
        validateOptional(target::getWindowSettings, target::setWindowSettings, windowSettings);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "null"})
    public void testUnreadableSettings(final String json) throws Exception {
        Files.writeString(settingsFile, json);

        validateGetDefaultPath(target::getSessionsPath);
    }

    private void validateGetDefaultPath(final Supplier<Path> getter) {
        Path path = getter.get();

        assertEquals(home, path, "Default path");
    }

    private void validateUpdatePath(final Supplier<Path> getter, final Consumer<Path> setter) throws IOException {
        Files.createDirectories(dummyPath);
        validate(getter, setter, dummyPath);
    }

    private void validateMissingPath(final Supplier<Path> getter, final Consumer<Path> setter) {
        validate(getter, setter, home);
    }

    private <T> void validateOptional(final Supplier<Optional<T>> getter, final Consumer<T> setter, final T value) {
        setter.accept(value);

        assertEquals(Optional.of(value), getter.get(), "Saved value");
    }

    private void validate(final Supplier<Path> getter, final Consumer<Path> setter, final Path expected) {
        Path value = dummyPath;
        validate(getter, setter, expected, value);
    }

    private <T> void validate(final Supplier<T> getter, final Consumer<T> setter, final T expected, final T value) {
        setter.accept(value);
        T path = getter.get();

        assertEquals(expected, path, "Saved value");
    }

    private void validateEmpty(final Supplier<Optional<?>> getter) {
        assertEquals(Optional.empty(), getter.get(), "Empty");
    }

    private WindowSettings buildWindowSettings() {
        WindowSettings settings = new WindowSettings();

        settings.setX(1);
        settings.setY(2);
        settings.setWidth(3);
        settings.setHeight(4);

        return settings;
    }
}
