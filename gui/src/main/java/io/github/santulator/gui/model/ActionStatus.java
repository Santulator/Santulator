/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.gui.model;

import java.util.Optional;

public enum ActionStatus {
    MAIN(false), SECONDARY(true), EXIT_FROM_MAIN(true), EXIT_FROM_SECONDARY(true);

    private final boolean isBusy;

    ActionStatus(final boolean isBusy) {
        this.isBusy = isBusy;
    }

    public boolean isBusy() {
        return isBusy;
    }

    public Optional<ActionStatus> beginSecondary() {
        return switch (this) {
            case MAIN -> Optional.of(SECONDARY);
            case SECONDARY, EXIT_FROM_MAIN, EXIT_FROM_SECONDARY -> Optional.empty();
        };
    }

    public Optional<ActionStatus> beginExit() {
        return switch (this) {
            case MAIN -> Optional.of(EXIT_FROM_MAIN);
            case SECONDARY -> Optional.of(EXIT_FROM_SECONDARY);
            case EXIT_FROM_MAIN, EXIT_FROM_SECONDARY -> Optional.empty();
        };
    }

    public Optional<ActionStatus> complete() {
        return switch (this) {
            case SECONDARY, EXIT_FROM_MAIN -> Optional.of(MAIN);
            case EXIT_FROM_SECONDARY -> Optional.of(SECONDARY);
            case MAIN -> Optional.empty();
        };
    }
}
