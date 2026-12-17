/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.model;

public record Person(
    String name,
    ParticipantRole role
) {
    public Person(final String name) {
        this(name, ParticipantRole.BOTH);
    }
}
