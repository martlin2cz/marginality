package cz.martlin.mgt.gui.tasksfile;

import cz.martlin.mgt.engine.datamodel.Tasklist;
import cz.martlin.mgt.engine.service.TasklistService;

import cz.martlin.mgt.gui.tasksfile.tasklist.TasklistManipulator;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import java.io.File;

/**
 * Wraps one loaded tasks file and mediates access to it: holds its tasklist, tracks whether it has
 * unsaved changes and saves it back.
 */
public class TasksFileManipulator {

    private final TasklistService service;
    private final File file;
    private final TasklistManipulator tasklistManipulator;
    private final BooleanProperty dirty;

    /**
     * Creates a manipulator of the given, already loaded, tasks file.
     */
    private TasksFileManipulator(TasklistService service, File file, Tasklist tasklist) {
        this.service = service;
        this.file = file;
        this.tasklistManipulator = TasklistManipulator.of(service, tasklist);
        this.dirty = new SimpleBooleanProperty(false);

        tasklistManipulator.setOnChanged(this::tasklistChanged);
    }

    /**
     * Loads the given tasks file, if there is any.
     *
     * @param file the tasks file, or {@code null}
     * @return the manipulator of the loaded file, or {@code null} if the file is {@code null}
     * @throws RuntimeException if the file cannot be loaded
     */
    public static TasksFileManipulator load(File file) {
        if (file == null) {
            return null;
        }

        TasklistService service = new TasklistService();
        Tasklist tasklist = service.load(file);

        return new TasksFileManipulator(service, file, tasklist);
    }

    /**
     * Returns the tasks file.
     */
    public File getFile() {
        return file;
    }

    /**
     * Returns the manipulator of the tasklist of the tasks file.
     */
    public TasklistManipulator getTasklist() {
        return tasklistManipulator;
    }

    /**
     * Returns the property indicating whether the tasklist has unsaved changes.
     */
    public ReadOnlyBooleanProperty dirtyProperty() {
        return dirty;
    }

    /**
     * Returns whether the tasklist has unsaved changes.
     */
    public boolean isDirty() {
        return dirty.get();
    }

    /**
     * Saves the current state of the tasklist to the tasks file.
     *
     * @throws RuntimeException if the file cannot be saved
     */
    public void save() {
        Tasklist tasklist = tasklistManipulator.populateTasklist();
        service.save(tasklist, file);

        dirty.set(false);
    }

    /**
     * Marks the tasklist as changed, which sets the dirty property to true.
     */
    private void tasklistChanged(TasklistManipulator tasklistManipulator) {
        dirty.set(true);
    }

    // TODO: add createNew method

}
