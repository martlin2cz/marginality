package cz.martlin.mgt.gui.tasksfile.tasklist;

import cz.martlin.mgt.engine.datamodel.Tasklist;
import cz.martlin.mgt.engine.service.TasklistService;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Wraps one loaded {@link Tasklist} and mediates every read and write access to it. The edits are
 * held in the observable properties and get populated into the tasklist only on
 * {@link #populateTasklist() request} (typically right before saving).
 */
public class TasklistManipulator {

    private final TasklistService tasklistService;
    private final Tasklist tasklist;

    private final StringProperty name;
    private final StringProperty description;
    private final ObservableList<String> tasks;

    private Consumer<TasklistManipulator> onChanged = t -> { };

    /**
     * Creates a manipulator of the given tasklist.
     *
     * @param tasklistService the service to access the tasklist with
     * @param tasklist the tasklist
     */
    public TasklistManipulator(TasklistService tasklistService, Tasklist tasklist) {
        this.tasklistService = tasklistService;
        this.tasklist = tasklist;

        this.name = new SimpleStringProperty(tasklist.getName());
        this.description = new SimpleStringProperty(tasklist.getDescription());
        this.tasks = FXCollections.observableArrayList(tasklist.getTasks());

        this.name.addListener((observable, oldValue, newValue) -> tasklistChanged("Changed name"));
        this.description.addListener((observable, oldValue, newValue) -> tasklistChanged("Changed description"));
        this.tasks.addListener((ListChangeListener<String>) change -> tasklistChanged("Changed tasks"));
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
     * Populates the current state of the properties into the underlying tasklist.
     *
     * @return the underlying tasklist, up to date
     */
    public Tasklist populateTasklist() {
        String currentName = name.get();
        tasklist.setName(currentName);

        String currentDescription = description.get();
        tasklist.setDescription(currentDescription);

        List<String> currentTasks = new ArrayList<>(tasks);
        tasklist.setTasks(currentTasks);

        return tasklist;
    }

    /**
     * Returns the name of the tasklist.
     */
    public StringProperty nameProperty() {
        return name;
    }

    /**
     * Returns the description of the tasklist.
     */
    public StringProperty descriptionProperty() {
        return description;
    }

    /**
     * Returns the live list of the task item texts.
     */
    public ObservableList<String> getTasks() {
        return tasks;
    }

    /** Sets the callback to be called when the tasklist is changed. */
    public void setOnChanged(Consumer<TasklistManipulator> onChanged) {
        this.onChanged = onChanged;
    }

    /** Calls the onChanged callback to notify that the tasklist has changed. */
    private void tasklistChanged(String cause) {
        System.out.println("Tasklist got changed (" + cause + ")");

        onChanged.accept(this);
    }

}
