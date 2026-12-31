/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.gui.main;

import com.google.inject.AbstractModule;
import com.google.inject.Module;
import io.github.santulator.core.SantaException;
import io.github.santulator.gui.common.GuiTaskHandler;
import io.github.santulator.gui.common.GuiTaskHandlerForTesting;
import io.github.santulator.gui.common.Placement;
import io.github.santulator.gui.dialogues.FileDialogue;
import io.github.santulator.gui.dialogues.FileDialogueFactory;
import io.github.santulator.gui.dialogues.FileDialogueType;
import io.github.santulator.gui.i18n.I18nKey;
import io.github.santulator.gui.services.DesktopResourceTool;
import io.github.santulator.gui.services.EnvironmentManager;
import io.github.santulator.gui.services.PlacementManager;
import io.github.santulator.gui.settings.SettingsManager;
import io.github.santulator.gui.settings.SettingsManagerImpl;
import io.github.santulator.model.SessionState;
import io.github.santulator.session.SessionSerialiser;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.api.FxRobot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static io.github.santulator.gui.main.GuiTestConstants.WINDOW_HEIGHT;
import static io.github.santulator.gui.main.GuiTestConstants.WINDOW_WIDTH;
import static io.github.santulator.test.core.TestResourceTool.copyResource;
import static java.util.stream.Collectors.toUnmodifiableSet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testfx.api.FxToolkit.registerPrimaryStage;
import static org.testfx.api.FxToolkit.setupApplication;

@ExtendWith(MockitoExtension.class)
@Timeout(value = 5, unit = TimeUnit.MINUTES)
@SuppressWarnings("PMD.UnitTestShouldIncludeAssert") // The steps make the assertions
public class GuiTest implements GuiTestValidator {
    @TempDir
    private Path directory;

    @Mock
    private EnvironmentManager environmentManager;

    @Mock
    private PlacementManager placementManager;

    @Mock
    private FileDialogueFactory fileDialogueFactory;

    @Mock
    private FileDialogue fileDialogue;

    @Mock
    private DesktopResourceTool desktopResourceTool;

    @Captor
    private ArgumentCaptor<I18nKey> webPageCaptor;

    @Captor
    private ArgumentCaptor<Path> pathCaptor;

    private SantulatorGuiExecutable executable;

    @BeforeAll
    public static void setupSpec() throws Exception {
        registerPrimaryStage();
    }

    @BeforeEach
    public void setUp() throws Exception {
        when(environmentManager.useSystemMenuBar()).thenReturn(false);
        when(environmentManager.isExitOptionShown()).thenReturn(true);
        when(placementManager.getMainWindow()).thenReturn(new Placement(WINDOW_WIDTH, WINDOW_HEIGHT));

        Path settingsFile = directory.resolve(SettingsManagerImpl.SETTINGS_JSON);
        SettingsManager settingsManager = new SettingsManagerImpl(settingsFile);

        CoreGuiModule coreModule = new CoreGuiModule();
        Module testModule = new AbstractModule() {
            @Override
            protected void configure() {
                bind(SettingsManager.class).toInstance(settingsManager);
                bind(FileDialogueFactory.class).toInstance(fileDialogueFactory);
                bind(EnvironmentManager.class).toInstance(environmentManager);
                bind(PlacementManager.class).toInstance(placementManager);
                bind(DesktopResourceTool.class).toInstance(desktopResourceTool);
                bind(GuiTaskHandler.class).to(GuiTaskHandlerForTesting.class);
            }
        };
        SantulatorGuiExecutable.installLogBridge();
        SantulatorGuiExecutable.setModules(coreModule, testModule);

        executable = (SantulatorGuiExecutable) setupApplication(SantulatorGuiExecutable.class);
    }

    @Override
    public void setUpFileDialogue(final FileDialogueType dialogueType, final String file) {
        try {
            setUpFileDialogue(dialogueType, copyResource(directory, file));
        } catch (final IOException e) {
            String message = "Unable to open file %s".formatted(file);

            throw new SantaException(message, e);
        }
    }

    @Override
    public void setUpFileDialogue(final FileDialogueType dialogueType, final Path file) {
        when(fileDialogueFactory.create(eq(dialogueType), any(Stage.class))).thenReturn(fileDialogue);
        when(fileDialogue.chooseFile()).thenReturn(Optional.of(file));
    }

    @Test
    public void testWalkThrough() {
        GuiTestSteps steps = new GuiTestSteps(new FxRobot(), this, directory);

        steps.part1SetupDraw();
        steps.part2ChangeSessions();
        steps.part3RunDraw();
        steps.part4AboutDialogue();
        steps.part5WebLinks();
        steps.part6Exit();
    }

    @Override
    public void validateWebPage(final I18nKey key) {
        verify(desktopResourceTool, atLeastOnce()).showWebPage(webPageCaptor.capture());
        assertEquals(key, webPageCaptor.getValue(), "Website");
    }

    @Override
    public void validateOpenPath(final Path path) {
        verify(desktopResourceTool, atLeastOnce()).openPath(pathCaptor.capture());
        assertEquals(path, pathCaptor.getValue(), "Path");
    }

    @Override
    public void validateSavedSession(final Path file, final SessionState expected) {
        SessionSerialiser serialiser = executable.getInstance(SessionSerialiser.class);
        SessionState state = serialiser.read(file);

        assertEquals(expected, state);
    }

    @Override
    public void validateDraw(final Path directory, final String... names) {
        try (Stream<Path> files = Files.list(directory)) {
            Set<Path> result = files
                .collect(toUnmodifiableSet());
            Set<Path> expected = Stream.of(names)
                .map(directory::resolve)
                .collect(toUnmodifiableSet());

            assertEquals(expected, result);
        } catch (final IOException e) {
            String message = "Unable to list directory '%s'"
                .formatted(directory);

            throw new SantaException(message, e);
        }
    }
}
