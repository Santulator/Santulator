/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.reader;

import io.github.santulator.core.ExcelTool;
import io.github.santulator.core.SantaException;
import io.github.santulator.model.DrawRequirements;
import io.github.santulator.model.ParticipantRole;
import io.github.santulator.model.Person;
import io.github.santulator.model.Restriction;
import jakarta.inject.Singleton;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static io.github.santulator.core.CoreConstants.LOCALE;
import static java.util.stream.Collectors.toMap;

@Singleton
public class ExcelRequirementsReader implements RequirementsReader {
    private static final String ERROR_DUPLICATE = "Duplicate person %s in spreadsheet '%s'";

    private static final String ERROR_UNKNOWN = "Unknown person %s in spreadsheet '%s'";

    private static final String ERROR_BLANK = "Row %d contains a blank cell in spreadsheet '%s'";

    private static final String ERROR_ROLE = "Bad role name in spreadsheet '%s'";

    @Override
    public DrawRequirements read(final String name, final InputStream stream) {
        List<List<String>> content = readContent(name, stream);
        List<Person> participants = content.stream()
            .map(l -> new Person(l.get(0), role(name, l)))
            .toList();
        Map<String, Person> participantMap = participantMap(name, participants);
        List<Restriction> restrictions = restrictions(name, participantMap, content);

        return new DrawRequirements(participants, restrictions);
    }

    private ParticipantRole role(final String name, final List<String> l) {
        if (l.size() >= 2) {
            String text = l.get(1);

            if (text != null) {
                try {
                    return ParticipantRole.valueOf(text.trim().toUpperCase(LOCALE));
                } catch (IllegalArgumentException e) {
                    String message = ERROR_ROLE
                        .formatted(name);

                    throw new SantaException(message, e);
                }
            }
        }

        String message = ERROR_ROLE
            .formatted(name);

        throw new SantaException(message);
    }

    private List<Restriction> restrictions(final String name, final Map<String, Person> people, final List<List<String>> content) {
        return content.stream()
            .flatMap(l -> restrictionsForPerson(name, people, l))
            .toList();
    }

    private Stream<Restriction> restrictionsForPerson(final String name, final Map<String, Person> people, final List<String> line) {
        Person from = people.get(line.get(0));

        return line.subList(2, line.size()).stream()
            .map(n -> restriction(name, people, from, n));
    }

    private Restriction restriction(final String name, final Map<String, Person> people, final Person fromPerson, final String to) {
        Person toPerson = people.get(to);

        if (toPerson == null) {
            String message = ERROR_UNKNOWN
                .formatted(to, name);

            throw new SantaException(message);
        }

        return new Restriction(fromPerson, toPerson);
    }

    private Map<String, Person> participantMap(final String name, final List<Person> participants) {
        return participants.stream()
            .collect(toMap(Person::name, Function.identity(), (p1, _) -> {
                String message = ERROR_DUPLICATE
                    .formatted(p1, name);

                throw new SantaException(message);
            }));
    }

    private List<List<String>> readContent(final String name, final InputStream stream) {
        List<List<String>> content = ExcelTool.readContent(name, stream);

        rejectBlanks(name, content);

        return content;
    }

    private void rejectBlanks(final String name, final List<List<String>> lines) {
        OptionalInt result = IntStream.range(0, lines.size())
            .filter(i -> lines.get(i).contains(null))
            .findFirst();

        result.ifPresent(i -> {
            String message = ERROR_BLANK
                .formatted(i + 1, name);

            throw new SantaException(message);
        });
    }
}
