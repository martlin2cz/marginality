package cz.martlin.mgt.gui.tasksfile;


import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import javafx.scene.layout.BorderPane;

/**
 * Placeholder shown in place of the {@link cz.martlin.mgt.gui.tasksfile.tasklist.MgtTasklistView}
 * while no tasks file is opened.
 */
public class MgtTasksFileTasklistPlaceholderPane extends BorderPane {

    public MgtTasksFileTasklistPlaceholderPane() {
        JavaFxUtils.loadFxml(this);
    }

}
