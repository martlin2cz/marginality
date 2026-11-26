package cz.martlin.mgt.gui.tasksfile;


import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import cz.martlin.mgt.gui.tasksfile.header.MgtTasksFileHeaderPane;
import cz.martlin.mgt.gui.tasksfile.tasklist.MgtTasklistView;
import cz.martlin.mgt.gui.tasksfile.tasklist.TasklistManipulator;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonType;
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
        headerView.setOnFileChangeRequested(this::openFile);
        headerView.setOnNewRequested(this::createNewFile);
        headerView.setOnSaveRequested(this::saveChanges);

        setTo(null);
    }

    /**
     * Opens the given file: makes it the opened one, shows it in the header and its tasklist in the
     * center. If the currently opened file has unsaved changes, asks the user to save them first.
     * Keeps the current file opened if the user cancels or the file cannot be loaded.
     *
     * @param fileToOpen the file to open
     */
    public void openFile(File fileToOpen) {
        boolean saved = resolveUnsavedChanges();
        if (!saved) {
            return;
        }

        TasksFileManipulator newFileManipulator;
        try {
            newFileManipulator = TasksFileManipulator.load(fileToOpen);
        } catch (RuntimeException e) {
            JavaFxUtils.showError("Failed to open " + fileToOpen, e);
            return;
        }

        setTo(newFileManipulator);
    }

    /**
     * Creates a new file: makes it the opened one, shows it in the header and its tasklist in the
     * center. If the currently opened file has unsaved changes, asks the user to save them first.
     * Keeps the current file opened if the user cancels or the file cannot be created.
     *
     * @param fileToCreate the file to create
     */
    public void createNewFile(File fileToCreate) {
        boolean saved = resolveUnsavedChanges();
        if (!saved) {
            return;
        }

        TasksFileManipulator newFileManipulator;
        try {
            newFileManipulator = TasksFileManipulator.createNew(fileToCreate);
        } catch (RuntimeException e) {
            JavaFxUtils.showError("Failed to create " + fileToCreate, e);
            return;
        }

        setTo(newFileManipulator);
    }

    /**
     * Makes sure no unsaved changes get lost, typically before closing the file: if there are any,
     * asks the user whether to save them, and does so.
     *
     * @return {@code true} if the file may be closed (no changes, changes saved or deliberately
     *     discarded), {@code false} if the user cancelled or the save failed
     */
    public boolean resolveUnsavedChanges() {
        if (fileManipulator == null || !fileManipulator.isDirty()) {
            return true;
        }

        ButtonType answer = JavaFxUtils.askYesNoCancel("Unsaved changes", "Save changes?");

        if (answer == ButtonType.YES) {
            return saveChanges();
        } else if (answer == ButtonType.NO) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Saves the currently opened file, if any; returns whether it succeeded.
     */
    private boolean saveChanges() {
        try {
            fileManipulator.save();
            return true;
        } catch (RuntimeException e) {
            JavaFxUtils.showError("Failed to save " + fileManipulator.getFile(), e);
            return false;
        }
    }

    /**
     * Makes the given tasks file the opened one and shows it, or the placeholder if there is none.
     */
    private void setTo(TasksFileManipulator fileManipulator) {
        this.fileManipulator = fileManipulator;

        headerView.setFileManipulator(fileManipulator);

        if (fileManipulator != null) {
            setContentToTasklist(fileManipulator);
        } else {
            setContentToEmptyState();
        }
    }

    /**
     * Shows the tasklist of the given tasks file in the center.
     */
    private void setContentToTasklist(TasksFileManipulator fileManipulator) {
        TasklistManipulator tasklistManipulator = fileManipulator.getTasklist();

        MgtTasklistView node = new MgtTasklistView();
        node.setTasklist(tasklistManipulator);

        this.setCenter(node);
    }

    /**
     * Shows the placeholder in the center instead of a tasklist.
     */
    private void setContentToEmptyState() {
        MgtTasksFileTasklistPlaceholderPane node = new MgtTasksFileTasklistPlaceholderPane();
        this.setCenter(node);
    }

}
