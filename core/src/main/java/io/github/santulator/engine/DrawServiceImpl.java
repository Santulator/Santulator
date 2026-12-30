/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.engine;

import io.github.santulator.core.SantaException;
import io.github.santulator.matcher.MatchingEngine;
import io.github.santulator.model.DrawRequirements;
import io.github.santulator.model.DrawSelection;
import io.github.santulator.model.GiverAssignment;
import io.github.santulator.model.ParticipantRole;
import io.github.santulator.model.Person;
import jakarta.inject.Singleton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import static java.util.stream.Collectors.toUnmodifiableSet;

@Singleton
public class DrawServiceImpl implements DrawService {
    @Override
    public DrawSelection draw(final DrawRequirements requirements) {
        List<Person> givers = participants(requirements, ParticipantRole::isGiver);
        List<Person> receivers = shuffle(participants(requirements, ParticipantRole::isReceiver));
        Set<GiverAssignment> restrictions = restrictions(requirements);
        MatchingEngine engine = new MatchingEngine(givers, receivers, restrictions);
        DrawSelection selection = engine.findMatch()
            .map(DrawSelection::new)
            .orElseThrow(() -> new SantaException("Unable to find match"));

        DrawValidationTool.validate(requirements, selection);

        return selection;
    }

    private List<Person> participants(final DrawRequirements requirements, final Predicate<ParticipantRole> roleFilter) {
        return requirements.participants().stream()
            .filter(p -> roleFilter.test(p.role()))
            .toList();
    }

    private <T> List<T> shuffle(final List<T> original) {
        List<T> result = new ArrayList<>(original);

        Collections.shuffle(result);

        return result;
    }

    private Set<GiverAssignment> restrictions(final DrawRequirements requirements) {
        return requirements.restrictions().stream()
            .map(r -> new GiverAssignment(r.fromPerson(), r.toPerson()))
            .collect(toUnmodifiableSet());
    }

}
