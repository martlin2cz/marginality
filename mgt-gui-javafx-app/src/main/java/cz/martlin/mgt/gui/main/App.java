package cz.martlin.mgt.gui.main;

import cz.martlin.mgt.gui.tasksfile.MgtTasksFilePane;
import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.File;


/**
 * JavaFX App
 */
public class App extends Application {

    private static final double INITIAL_HEIGHT = 600;
    private static final double INITIAL_WIDTH = 400;
    private static final String TITLE = "Marginality";

    @Override
    public void start(Stage stage) {
        File fileToOpen =  pickFileToOpen(stage);

        MgtTasksFilePane pane = new MgtTasksFilePane();
        if (fileToOpen != null) {
            pane.openFile(fileToOpen);
        }

        stage.setOnCloseRequest(event -> {
            boolean saved = pane.resolveUnsavedChanges();
            if (!saved) {
                event.consume();
            }
        });

        JavaFxUtils.showScene(stage, pane, INITIAL_WIDTH, INITIAL_HEIGHT, TITLE);
    }

    private File pickFileToOpen(Stage stage) {
        if (getParameters().getRaw().isEmpty()) {
            return null;
        }

        String pathStr = getParameters().getRaw().get(0);
        File pathFile = new File(pathStr);
        if (!pathFile.isFile()) {
            throw new IllegalArgumentException("Provided path is not a file: " + pathFile);
        }

        return pathFile;
    }

    public static void main(String[] args) {
        launch(args);
    }

}