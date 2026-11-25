package cz.martlin.mgt.engine.manipulator;

import cz.martlin.mgt.engine.datamodel.Tasklist;

import java.util.ArrayList;
import java.util.List;

/**
 *  Builder for creating a {@link Tasklist} instance.
 */
public class TaskListBuilder {

    private String heading;
    private final StringBuilder description = new StringBuilder();
    private final List<String> tasks = new ArrayList<>();

    public void setHeading(String heading) {
        if (this.heading != null) {
            throw new IllegalStateException("Heading has already been set");
        }
        this.heading = heading;
    }

    public void addDescription(String paragraph) {
        if (!description.isEmpty()) {
            description.append("\n\n");
        }
        description.append(paragraph);
    }

    public void addListItem(String listItem) {
        tasks.add(listItem);
    }

    public Tasklist build() {
        return new Tasklist(heading, description.toString(), tasks);
    }
}
