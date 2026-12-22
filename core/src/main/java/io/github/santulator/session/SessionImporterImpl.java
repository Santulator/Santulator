/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.session;

import io.github.santulator.core.ExcelTool;
import io.github.santulator.core.SantaException;
import io.github.santulator.model.ParticipantRole;
import io.github.santulator.model.ParticipantState;
import jakarta.inject.Singleton;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import static io.github.santulator.session.FileNameTool.filename;

@Singleton
public class SessionImporterImpl implements SessionImporter {
    @Override
    public List<ParticipantState> importParticipants(final Path file) {
        try (InputStream in = new BufferedInputStream(Files.newInputStream(file))) {
            List<List<String>> lines = ExcelTool.readContent(filename(file), in);
            List<ParticipantState> result = lines.stream()
                .map(l -> l.get(0))
                .filter(Objects::nonNull)
                .map(n -> new ParticipantState(n, ParticipantRole.BOTH))
                .toList();

            if (result.isEmpty()) {
                String message = "No participants found in file '%s'"
                    .formatted(file);

                throw new SantaException(message);
            } else {
                return result;
            }
        } catch (IOException e) {
            String message = "Unable to read file '%s'"
                .formatted(file);

            throw new SantaException(message, e);
        }
    }
}
