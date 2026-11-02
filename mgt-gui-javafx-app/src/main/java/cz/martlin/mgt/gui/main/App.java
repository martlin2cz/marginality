package cz.martlin.mgt.gui.main;

import cz.martlin.mgt.engine.datamodel.Tasklist;
import cz.martlin.mgt.engine.service.TasklistService;
import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import cz.martlin.mgt.gui.tasklist.MgtTasklistView;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;


/**
 * JavaFX App
 */
public class App extends Application {

    private static final double INITIAL_HEIGHT = 600;
    private static final double INITIAL_WIDTH = 400;
    private static final String TITLE = "Marginality";

    @Override
    public void start(Stage stage) {
        Tasklist tasklist = loadTasklist();

        MgtTasklistView pane = new MgtTasklistView();
        pane.setTasklist(tasklist);

        JavaFxUtils.showScene(stage, pane, INITIAL_WIDTH, INITIAL_HEIGHT, TITLE);
    }

    private Tasklist loadTasklist() {
        if (getParameters().getRaw().isEmpty()) {
            throw new IllegalArgumentException("No path to tasklist provided");
        }
        String pathStr = getParameters().getRaw().get(0);
        File pathFile = new File(pathStr);
        if (!pathFile.isFile()) {
            throw new IllegalArgumentException("Provided path is not a file: " + pathFile);
        }

        TasklistService service = new TasklistService();
        return service.load(pathFile);
    }

    public static void main(String[] args) {
        launch(args);
    }

}