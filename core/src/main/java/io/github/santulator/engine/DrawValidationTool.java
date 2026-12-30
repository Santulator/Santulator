/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.engine;

import io.github.santulator.core.SantaException;
import io.github.santulator.model.DrawRequirements;
import io.github.santulator.model.DrawSelection;
import io.github.santulator.model.GiverAssignment;
import io.github.santulator.model.Person;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toUnmodifiableSet;

public final class DrawValidationTool {
    private DrawValidationTool() {
        // Prevent instantiation - all methods are static
    }

    public static void validate(final DrawRequirements requirements, final DrawSelection selection) {
        validateRestrictions(requirements, selection);
        validateRecipients(requirements, selection);
        validateGivers(requirements, selection);
    }

    private static void validateRestrictions(final DrawRequirements requirements, final DrawSelection selection) {
        Set<GiverAssignment> prohibited = requirements.restrictions().stream()
            .map(r -> new GiverAssignment(r.fromPerson(), r.toPerson()))
            .collect(toUnmodifiableSet());
        Optional<GiverAssignment> badAssignment = selection.givers().stream()
            .filter(prohibited::contains)
            .findFirst();

        badAssignment.ifPresent(giverAssignment -> {
            String message = "Bad present assignment %s"
                .formatted(giverAssignment);

            throw new SantaException(message);
        });
    }

    private static void validateRecipients(final DrawRequirements requirements, final DrawSelection selection) {
        validateSide(requirements, selection, GiverAssignment::to, p1 -> p1.role().isReceiver(), "receiver");
    }

    private static void validateGivers(final DrawRequirements requirements, final DrawSelection selection) {
        validateSide(requirements, selection, GiverAssignment::from, p1 -> p1.role().isGiver(), "giver");
    }

    private static void validateSide(final DrawRequirements requirements, final DrawSelection selection, final Function<GiverAssignment, Person> extractSide,
                                     final Predicate<Person> roleFilter, final String sideName) {
        Set<Person> expected = requirements.participants().stream()
            .filter(roleFilter)
            .collect(toUnmodifiableSet());
        Map<Person, Long> appearances = selection.givers().stream()
            .collect(groupingBy(extractSide, counting()));

        appearances.keySet().stream()
            .filter(p -> !expected.contains(p))
            .findFirst()
            .ifPresent(p -> {
                String message = "Invalid %s '%s'"
                    .formatted(sideName, p.name());

                throw new SantaException(message);
            });
        appearances.entrySet().stream()
            .filter(e -> e.getValue() > 1)
            .map(Map.Entry::getKey)
            .findFirst()
            .ifPresent(p -> {
                String message = "Duplicate %s '%s'"
                    .formatted(sideName, p.name());

                throw new SantaException(message);
            });
        requirements.participants().stream()
            .filter(roleFilter)
            .filter(key -> !appearances.containsKey(key))
            .findFirst()
            .ifPresent(p -> {
                String message = "Missing %s '%s'"
                    .formatted(sideName, p.name());

                throw new SantaException(message);
            });
    }
}
