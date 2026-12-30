/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.session;

import io.github.santulator.core.SantaException;
import io.github.santulator.model.DrawRequirements;
import io.github.santulator.model.ParticipantState;
import io.github.santulator.model.Person;
import io.github.santulator.model.Restriction;
import io.github.santulator.model.SessionState;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;

public class SessionStateTranslatorImpl implements SessionStateTranslator {
    @Override
    public DrawRequirements toRequirements(final SessionState state) {
        List<ParticipantState> inputParticipants = state.getParticipants();
        Map<String, Person> people = buildMap(inputParticipants);
        List<Restriction> restrictions = inputParticipants.stream()
            .flatMap(p -> restrictions(people, p))
            .toList();

        return new DrawRequirements(people.values(), restrictions);
    }

    private Stream<Restriction> restrictions(final Map<String, Person> people, final ParticipantState participant) {
        return participant.exclusions().stream()
            .map(n -> new Restriction(person(people, participant.name()), person(people, n)));
    }

    private Person person(final Map<String, Person> people, final String name) {
        Person person = people.get(name);

        if (person == null) {
            String message = "Unknown person '%s'".formatted(name);

            throw new SantaException(message);
        } else {
            return person;
        }
    }

    private Map<String, Person> buildMap(final List<ParticipantState> participants) {
        return participants.stream()
            .map(SessionStateTranslatorImpl::toPerson)
            .collect(toMap(Person::name, identity(), (p, _) -> {
                String message = "Duplicate participant '%s'"
                    .formatted(p.name());

                throw new SantaException(message);
            }));
    }

    private static Person toPerson(final ParticipantState participant) {
        String name = participant.name();

        if (StringUtils.isBlank(name)) {
            throw new SantaException("Empty participant name");
        } else {
            return new Person(name, participant.role());
        }
    }
}
