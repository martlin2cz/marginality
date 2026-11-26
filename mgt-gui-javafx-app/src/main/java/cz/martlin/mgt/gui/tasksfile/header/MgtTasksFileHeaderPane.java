package cz.martlin.mgt.gui.tasksfile.header;

import cz.martlin.mgt.gui.helpers.FileDialogs;
import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import cz.martlin.mgt.gui.tasksfile.TasksFileManipulator;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.stage.Window;

import java.io.File;
import java.util.function.Consumer;

/**
 * Header bar component showing the currently opened tasks file and an action buttons for opening, creating and saving files.
 * It is a dumb view: it does not know what file is currently opened, it just shows the file given to it
 * and reports user actions to its handlers.
 */
public class MgtTasksFileHeaderPane extends BorderPane {

    private static final String NO_FILE_TEXT = "(no file loaded)";

    private Consumer<File> onFileChangeRequested = file -> { };
    private Consumer<File> onNewRequested = file -> { };
    private Runnable onSaveRequested = () -> { };

    private TasksFileManipulator fileManipulator;

    @FXML
    private Label pathLabel;

    @FXML
    private Button saveButton;

    @FXML
    private Button loadButton;

    @FXML
    private Button newButton;

    public MgtTasksFileHeaderPane() {
        JavaFxUtils.loadFxml(this);
        JavaFxUtils.loadStylesheet(this);
    }


    /**
     * Sets the handler to be invoked with the file the user picked to open.
     */
    public void setOnFileChangeRequested(Consumer<File> onFileChangeRequested) {
        this.onFileChangeRequested = onFileChangeRequested;
    }

    /**
     * Sets the handler to be invoked with the file the user picked to create.
     */
    public void setOnNewRequested(Consumer<File> onNewRequested) {
        this.onNewRequested = onNewRequested;
    }

    /**
     * Sets the handler to be invoked when the user clicks the Save button.
     */
    public void setOnSaveRequested(Runnable onSaveRequested) {
        this.onSaveRequested = onSaveRequested;
    }

    /**
     * Sets the label to show the given file, or the placeholder if there is none.
     *
     * @param fileManipulator the file to show, or {@code null} for none
     */
    public void setFileManipulator(TasksFileManipulator fileManipulator) {
        this.fileManipulator = fileManipulator;

        populateFileManipulator(fileManipulator);
    }

    private void populateFileManipulator(TasksFileManipulator fileManipulator) {
        if (fileManipulator != null) {
            setLabelToFile(fileManipulator.getFile());
            bindSaveButonEnablement(fileManipulator.dirtyProperty());
        } else {
            setLabelToFile(null);
            bindSaveButonEnablement(null);
        }
    }


    public void setLabelToFile(File file) {
        if (file != null) {
            String fileName = file.getName();
            pathLabel.setText(fileName);

            String absoluteFile = file.getAbsolutePath();
            Tooltip tooltip = new Tooltip(absoluteFile);
            pathLabel.setTooltip(tooltip);
        } else {
            pathLabel.setText(NO_FILE_TEXT);
            pathLabel.setTooltip(null);
        }
    }


    private void bindSaveButonEnablement(ReadOnlyBooleanProperty dirtyProperty) {
        if (dirtyProperty != null) {
            BooleanBinding saveDisabled = dirtyProperty.not();
            saveButton.disableProperty().bind(saveDisabled);
        } else {
            saveButton.disableProperty().unbind();
            saveButton.setDisable(true);
        }
    }

    /**
     * Handles the Open button: lets the user pick a file and reports it to the handler.
     */
    @FXML
    private void onOpen() {
        Window currentWindow = JavaFxUtils.currentWindow(pathLabel);
        File selectedFile = FileDialogs.askForFileForRead(currentWindow);
        if (selectedFile == null) {
            return;
        }

        onFileChangeRequested.accept(selectedFile);
    }

    @FXML
    private void onSave() {
        onSaveRequested.run();
    }

    @FXML
    private void onNew() {
        Window currentWindow = JavaFxUtils.currentWindow(pathLabel);
        File selectedFile = FileDialogs.askForFileForWrite(currentWindow);
        if (selectedFile == null) {
            return;
        }

        onNewRequested.accept(selectedFile);
    }
}
