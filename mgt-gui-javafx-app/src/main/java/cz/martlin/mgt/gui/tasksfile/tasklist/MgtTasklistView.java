package cz.martlin.mgt.gui.tasksfile.tasklist;

import cz.martlin.mgt.engine.datamodel.Tasklist;
import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import java.util.List;

import cz.martlin.mgt.gui.helpers.crudlist.*;
import javafx.beans.property.ObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Editor of a single {@link Tasklist}: its name, description and tasks. Starts empty; the tasklist
 * is {@link #setTasklist(TasklistManipulator) set} exactly once, which binds the controls to it.
 */
public class MgtTasklistView extends VBox {

    private TasklistTaskCrudListViewDataControlFactory dataControlFactory;

    @FXML
    private TextField nameField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private CrudListView<String, TextField> tasksList;

    public MgtTasklistView() {
         dataControlFactory = new TasklistTaskCrudListViewDataControlFactory();

        JavaFxUtils.loadFxml(this);
        JavaFxUtils.loadStylesheet(this);
    }

    /**
     * Wires up the model-independent parts of the controls.
     */
    @FXML
    private void initialize() {

    }

    /**
     * Sets the tasklist to edit and binds the controls to it. To be called only once.
     *
     * @param tasklist the tasklist to edit
     * @throws MgtJavaFxInitException if the tasklist is null
     */
    public void setTasklist(TasklistManipulator tasklist) {
        JavaFxUtils.checkModel(tasklist, "tasklist");

        bindToTasklist(tasklist);
    }

    /**
     * Fills the controls from the tasklist.
     */
    private void bindToTasklist(TasklistManipulator tasklist) {
        nameField.textProperty().bindBidirectional(tasklist.nameProperty());

        descriptionArea.textProperty().bindBidirectional(tasklist.descriptionProperty());

        ObservableList<String> tasks = tasklist.getTasks();
        tasksList.setItems(tasks);
    }

    /** Returns the factory for creating controls for tasks in the list. */
    public ICrudListViewDataControlFactory<String, TextField> getTaskControlFactory() {
        return dataControlFactory;
    }

    /**
     * The factory for creating controls for tasks in the list. Creates a {@link TextField} for each task.
     */
    private class TasklistTaskCrudListViewDataControlFactory implements ICrudListViewDataControlFactory<String, TextField> {
        @Override
        public TextField createControl(CrudListView<String, TextField> view, ObjectProperty<String> value) {
            TextField textField = new TextField();

            textField.textProperty().bindBidirectional(value);

            return textField;
        }
    }
}
