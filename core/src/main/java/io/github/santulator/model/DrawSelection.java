/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.model;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

public record DrawSelection(
    Set<GiverAssignment> givers
) {
    public DrawSelection {
        givers = Set.copyOf(givers);
    }

    public DrawSelection(final Collection<GiverAssignment> givers) {
        this(Set.copyOf(givers));
    }

    @Override
    public String toString() {
        Stream<String> assignments = givers.stream()
            .map(g -> "%s -> %s".formatted(g.from().name(), g.to().name()));

        return Stream.concat(Stream.of("DRAW SELECTION"), assignments)
            .collect(joining("\n"));
    }
}
