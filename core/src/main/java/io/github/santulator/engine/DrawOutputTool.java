/*
 * Open Source Software published under the Apache Licence, Version 2.0.
 */

package io.github.santulator.engine;

import io.github.santulator.model.DrawRequirements;
import io.github.santulator.model.DrawSelection;
import io.github.santulator.model.GiverAssignment;
import io.github.santulator.model.Person;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DrawOutputTool {
    private static final Logger LOG = LoggerFactory.getLogger(DrawOutputTool.class);

    private final List<Person> participants = new ArrayList<>();

    public DrawOutputTool(final DrawRequirements requirements) {
        participants.addAll(requirements.participants());
        Collections.shuffle(participants);
    }

    public void showSelection(final DrawSelection selection) {
        selection.givers().forEach(this::showAssignment);
    }

    private void showAssignment(final GiverAssignment assignment) {
        String from = assignment.from().name();
        int to = participants.indexOf(assignment.to()) + 1;

        LOG.info("{} -> {}", from, to);
    }
}
