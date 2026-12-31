/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.matcher;

import io.github.santulator.model.GiverAssignment;
import io.github.santulator.model.Person;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static java.util.stream.Collectors.toUnmodifiableSet;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MatchingEngineTestTool {
    private List<Person> participants;

    private Set<GiverAssignment> restrictions;

    private final Set<Optional<Set<GiverAssignment>>> expectations = new HashSet<>();

    public void setParticipants(final Person... participants) {
        this.participants = List.of(participants);
    }

    public void setRestrictions(final PairSetTool restrictions) {
        this.restrictions = restrictions.toSet();
    }

    public void setEmptyExpectations() {
        expectations.add(Optional.empty());
    }

    public void addExpectation(final PairSetTool expectation) {
        expectations.add(Optional.of(expectation.toSet()));
    }

    public void performValidation() {
        List<List<Person>> permutations = generatePermutations();
        Set<Optional<Set<GiverAssignment>>> matches = permutations.stream()
            .map(list -> matchSet(participants, list, restrictions))
            .collect(toUnmodifiableSet());

        assertEquals(expectations, matches, "Match set");
    }

    private Optional<Set<GiverAssignment>> matchSet(final List<Person> givers, final List<Person> receivers, final Set<GiverAssignment> restrictions) {
        MatchingEngine engine = new MatchingEngine(givers, receivers, restrictions);

        return engine.findMatch()
            .map(Set::copyOf);
    }

    private List<List<Person>> generatePermutations() {
        List<List<Person>> result = new ArrayList<>();

        addPermutations(result, new ArrayList<>(), new HashSet<>(participants));

        return result;
    }

    private void addPermutations(final List<List<Person>> accumulator, final List<Person> current, final Set<Person> remaining) {
        if (remaining.isEmpty()) {
            accumulator.add(current);
        } else {
            for (Person person : remaining) {
                List<Person> nextCurrent = new ArrayList<>(current);
                Set<Person> nextRemaining = new HashSet<>(remaining);

                nextCurrent.add(person);
                nextRemaining.remove(person);
                addPermutations(accumulator, nextCurrent, nextRemaining);
            }
        }
    }
}
