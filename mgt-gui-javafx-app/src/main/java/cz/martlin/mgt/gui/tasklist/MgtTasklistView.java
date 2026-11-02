package cz.martlin.mgt.gui.tasklist;

import cz.martlin.mgt.engine.datamodel.Tasklist;
import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import java.util.List;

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
 * is {@link #setTasklist(Tasklist) set} exactly once, which binds the controls to it.
 */
public class MgtTasklistView extends VBox {

    @FXML
    private TextField nameField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private ListView<String> tasksList;

    public MgtTasklistView() {
        JavaFxUtils.loadFxml(this);
        JavaFxUtils.loadStylesheet(this);
    }

    /**
     * Wires up the model-independent parts of the controls.
     */
    @FXML
    private void initialize() {
        tasksList.setCellFactory(listView -> createTaskCell());
    }

    /**
     * Sets the tasklist to edit and binds the controls to it. Can be called only once.
     *
     * @param tasklist the tasklist to edit
     * @throws IllegalStateException if the tasklist has already been set
     */
    public void setTasklist(Tasklist tasklist) {
        JavaFxUtils.checkModel(tasklist, "tasklist");

        bindToTasklist(tasklist);
    }

    /**
     * Fills the controls from the tasklist.
     */
    private void bindToTasklist(Tasklist tasklist) {
        String name = tasklist.getName();
        nameField.setText(name);

        String description = tasklist.getDescription();
        descriptionArea.setText(description);

        List<String> tasks = tasklist.getTasks();
        ObservableList<String> items = FXCollections.observableList(tasks);
        tasksList.setItems(items);
    }

    /**
     * Creates a cell showing a single task.
     */
    private ListCell<String> createTaskCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(String task, boolean empty) {
                super.updateItem(task, empty);
                if (empty || task == null) {
                    setText(null);
                } else {
                    setText(task);
                }
            }
        };
    }
}
