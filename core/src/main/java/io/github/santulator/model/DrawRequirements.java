/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.model;

import java.util.Collection;
import java.util.Set;

public record DrawRequirements(
    Set<Person> participants,
    Set<Restriction> restrictions
) {
    public DrawRequirements {
        participants = Set.copyOf(participants);
        restrictions = Set.copyOf(restrictions);
    }

    public DrawRequirements(final Collection<Person> participants, final Collection<Restriction> restrictions) {
        this(Set.copyOf(participants), Set.copyOf(restrictions));
    }
}
