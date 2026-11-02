package cz.martlin.mgt.gui.tasksfile;

import cz.martlin.mgt.engine.datamodel.Tasklist;
import cz.martlin.mgt.engine.service.TasklistService;

import cz.martlin.mgt.gui.tasksfile.tasklist.TasklistManipulator;

import java.io.File;

/**
 * Wraps one tasks file and mediates access to it, such as loading its tasklist.
 */
public class TasksFileManipulator {

    private final File file;

    /**
     * Creates a manipulator of the given tasks file.
     *
     * @param file the tasks file
     */
    public TasksFileManipulator(File file) {
        this.file = file;
    }

    /**
     * Creates a manipulator of the given tasks file, if there is any.
     *
     * @param file the tasks file, or {@code null}
     * @return the manipulator, or {@code null} if the file is {@code null}
     */
    public static TasksFileManipulator of(File file) {
        if (file != null) {
            return new TasksFileManipulator(file);
        } else {
            return null;
        }
    }

    /**
     * Returns the tasks file.
     *
     * @return the file this manipulator wraps
     */
    public File getFile() {
        return file;
    }

    /**
     * Loads the tasklist from the tasks file.
     *
     * @return the manipulator of the loaded tasklist
     */
    public TasklistManipulator loadTasklist() {
        TasklistService service = new TasklistService();

        Tasklist tasklist = service.load(file);
        return TasklistManipulator.of(service, tasklist);
    }

    // TODO: add createNew method

    // TODO: add save method

}
