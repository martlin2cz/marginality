package cz.martlin.mgt.gui.tasksfile.tasklist;

import cz.martlin.mgt.engine.datamodel.Tasklist;
import cz.martlin.mgt.engine.service.TasklistService;
import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import cz.martlin.mgt.gui.tasksfile.TasksFileManipulator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.util.List;

/**
 * Wraps one loaded {@link Tasklist} and mediates every read and write access to it, using the
 * engine's {@link TasklistService}.
 */
public class TasklistManipulator {

    private final TasklistService tasklistService;
    private final Tasklist tasklist;


    /**
     * Creates a manipulator of the given tasklist.
     *
     * @param tasklistService the service to access the tasklist with
     * @param tasklist the tasklist
     */
    public TasklistManipulator(TasklistService tasklistService, Tasklist tasklist) {
        this.tasklistService = tasklistService;
        this.tasklist = tasklist;
    }

    /**
     * Creates a manipulator of the given tasks file, if there is any.
     *
     * @param fileToOpen the tasks file, or {@code null}
     * @return the tasks file manipulator, or {@code null} if the file is {@code null}
     */
    public static TasksFileManipulator of(File fileToOpen) {
        if (fileToOpen == null) {
            return null;
        } else {
            return new TasksFileManipulator(fileToOpen);
        }
    }

    /**
     * Creates a manipulator of the given tasklist, if there is any.
     *
     * @param service the service to access the tasklist with
     * @param tasklist the tasklist, or {@code null}
     * @return the manipulator, or {@code null} if the tasklist is {@code null}
     */
    public static TasklistManipulator of(TasklistService service, Tasklist tasklist) {
        if (tasklist == null) {
            return null;
        } else {
            return new TasklistManipulator(service, tasklist);
        }
    }

    /**
     * Returns the tasklist's name.
     */
    public String getName() {
        return tasklist.getName();
    }

    /**
     * Returns the tasklist's description.
     */
    public String getDescription() {
        return tasklist.getDescription();
    }

    /**
     * Returns the live list of the task item texts.
     */
    public ObservableList<String> getTasks() {
        return FXCollections.observableList(tasklist.getTasks());
    }



}
