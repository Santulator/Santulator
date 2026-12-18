/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.model;

public record Restriction(
    Person fromPerson,
    Person toPerson
) {
    // No further record configuration required
}
