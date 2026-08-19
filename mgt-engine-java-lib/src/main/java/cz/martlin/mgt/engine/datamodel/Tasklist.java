package cz.martlin.mgt.engine.datamodel;

import java.util.List;
import java.util.Objects;

/**
 * Represents a tasklist.
 */
public class Tasklist {
        private String name;
        private String description;
        private List<String> tasks;

    public Tasklist(String name, String description, List<String> tasks) {
        this.name = name;
        this.description = description;
        this.tasks = tasks;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTasks() {
        return tasks;
    }

    public void setTasks(List<String> tasks) {
        this.tasks = tasks;
    }


    @Override
    public int hashCode() {
        int hash = 7;
        hash = 31 * hash + (name != null ? name.hashCode() : 0);
        hash = 31 * hash + (description != null ? description.hashCode() : 0);
        hash = 31 * hash + (tasks != null ? tasks.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Tasklist tasklist = (Tasklist) o;
        return Objects.equals(name, tasklist.name) && Objects.equals(description, tasklist.description) && Objects.equals(tasks, tasklist.tasks);
    }


    @Override
    public String toString() {
        return "Tasklist{name='" + name + "', description='" + description + "', tasks=" + tasks + '}';
    }
}

