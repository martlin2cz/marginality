package cz.martlin.mgt.gui.tasksfile.header;

import cz.martlin.mgt.gui.helpers.FileDialogs;
import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.stage.Window;

import java.io.File;
import java.util.function.Consumer;

/**
 * Header bar component showing the currently opened tasks file and an Open button. It holds no
 * state of its own: the file picked via Open is reported to the
 * {@link #setOnFileSelected(Consumer) handler}, and the owning pane tells it which file to
 * {@link #setToFile(File) show}.
 */
public class MgtTasksFileHeaderPane extends BorderPane {

    private static final String NO_FILE_TEXT = "(no file loaded)";

    private Consumer<File> onFileSelected = file -> { };

    @FXML
    private Label pathLabel;

    public MgtTasksFileHeaderPane() {
        JavaFxUtils.loadFxml(this);
        JavaFxUtils.loadStylesheet(this);
    }

    /**
     * Sets the handler to be invoked with the file the user picked to open.
     *
     * @param onFileSelected the handler
     */
    public void setOnFileSelected(Consumer<File> onFileSelected) {
        this.onFileSelected = onFileSelected;
    }

    /**
     * Shows the given file as the currently opened one.
     *
     * @param file the file to show, or {@code null} when none is opened
     */
    public void setToFile(File file) {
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

        onFileSelected.accept(selectedFile);
    }
}
