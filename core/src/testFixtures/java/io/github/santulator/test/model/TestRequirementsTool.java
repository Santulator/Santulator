/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.test.model;

import io.github.santulator.core.SantaException;
import io.github.santulator.model.DrawRequirements;
import io.github.santulator.model.Person;

import static io.github.santulator.model.ParticipantRole.BOTH;
import static io.github.santulator.model.ParticipantRole.GIVER;
import static io.github.santulator.model.ParticipantRole.RECEIVER;

public final class TestRequirementsTool {
    public static final DrawRequirements REQUIREMENTS = new RequirementsBuilder()
        .person("Albert", GIVER)
        .person("Beryl",  BOTH)
        .person("Carla",  BOTH)
        .person("David",  BOTH)
        .person("Edith",  BOTH)
        .person("Fred",   BOTH)
        .person("Gina",   BOTH)
        .person("Harry",  BOTH)
        .person("Iris",   BOTH)
        .person("John",   BOTH)
        .person("Kate",   RECEIVER)
        .mutualRestriction("Albert", "Beryl")
        .mutualRestriction("Carla",  "David")
        .mutualRestriction("Edith",  "Fred")
        .mutualRestriction("Gina",   "Harry")
        .mutualRestriction("Iris",   "John")
        .restrictions("John", "Harry")
        .build();

    private TestRequirementsTool() {
        // Prevent instantiation - all members are static
    }

    public static Person person(final DrawRequirements requirements, final String name) {
        return requirements.participants().stream()
            .filter(p -> p.name().equals(name))
            .findFirst()
            .orElseThrow(() -> unknownPerson(name));
    }

    private static SantaException unknownPerson(final String name) {
        String message = "Person %s doesn't exist"
            .formatted(name);

        return new SantaException(message);
    }
}
