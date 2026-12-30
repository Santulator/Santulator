package io.github.santulator.gui.main;

import io.github.santulator.core.SantaException;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.testfx.util.WaitForAsyncUtils.waitFor;
import static org.testfx.util.WaitForAsyncUtils.waitForAsyncFx;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;

public final class GuiWaitTool {
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private GuiWaitTool() {
        // Prevent instantiation - all members are static
    }

    public static void waitUntil(final String name, final Callable<Boolean> condition) {
        try {
            waitFor(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS, () -> readFx(condition));
        } catch (final TimeoutException e) {
            String message = "Timeout waiting for '%s'".formatted(name);

            throw new SantaException(message, e);
        }
        waitForFxEvents();
    }

    private static <T> T readFx(final Callable<T> callable) {
        return waitForAsyncFx(TIMEOUT.toMillis(), callable);
    }
}
