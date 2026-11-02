package cz.martlin.mgt.gui.tasksfile;


import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import cz.martlin.mgt.gui.tasksfile.header.MgtTasksFileHeaderPane;
import cz.martlin.mgt.gui.tasksfile.tasklist.MgtTasklistView;
import cz.martlin.mgt.gui.tasksfile.tasklist.TasklistManipulator;
import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;

import java.io.File;

/**
 * Pane showing a single tasks file: a header with the file's path and the file's contents. It is
 * the coordinator and the source of truth: it owns the currently opened file, handles the file
 * selected in the header and pushes the outcome to its child views.
 */
public class MgtTasksFilePane extends BorderPane {

    private TasksFileManipulator fileManipulator;

    @FXML
    private MgtTasksFileHeaderPane headerView;

    public MgtTasksFilePane() {
        JavaFxUtils.loadFxml(this);
    }

    /**
     * Wires up the header's file selection; called automatically once the FXML fields are injected.
     */
    @FXML
    private void initialize() {
        headerView.setOnFileSelected(this::openFile);
    }

    /**
     * Opens the given file: makes it the opened one, shows it in the header and its tasklist in the
     * center.
     *
     * @param fileToOpen the file to open
     */
    public void openFile(File fileToOpen) {
        fileManipulator = TasklistManipulator.of(fileToOpen);

        headerView.setToFile(fileToOpen);
        setToTasklist(fileManipulator);
    }

    /**
     * Shows the tasklist of the given tasks file, or the placeholder if there is none.
     *
     * @param fileManipulator the tasks file to show, or {@code null} for none
     */
    public void setTo(TasksFileManipulator fileManipulator) {
        if (fileManipulator != null) {
            setToTasklist(fileManipulator);
        } else {
            setToEmptyState();
        }
    }

    /**
     * Loads the tasklist of the given tasks file and shows it in the center.
     *
     * @param fileManipulator the tasks file to show
     */
    public void setToTasklist(TasksFileManipulator fileManipulator) {
        TasklistManipulator tasklistManipulator = fileManipulator.loadTasklist();

        MgtTasklistView node = new MgtTasklistView();
        node.setTasklist(tasklistManipulator);

        this.setCenter(node);
    }

    /**
     * Shows the placeholder in the center instead of a tasklist.
     */
    public void setToEmptyState() {
        MgtTasksFileTasklistPlaceholderPane node = new MgtTasksFileTasklistPlaceholderPane();
        this.setCenter(node);
    }


}
