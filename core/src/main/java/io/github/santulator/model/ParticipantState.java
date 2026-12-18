/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.model;

import java.util.List;

public record ParticipantState(
    String name,
    ParticipantRole role,
    List<String> exclusions
) {
    public ParticipantState {
        if (exclusions == null) {
            exclusions = List.of();
        } else {
            exclusions = List.copyOf(exclusions);
        }
    }

    public ParticipantState(final String name, final ParticipantRole role, final String... exclusions) {
        this(name, role, List.of(exclusions));
    }
}
