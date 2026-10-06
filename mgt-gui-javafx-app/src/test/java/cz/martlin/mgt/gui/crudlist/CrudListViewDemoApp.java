package cz.martlin.mgt.gui.crudlist;

import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import cz.martlin.mgt.gui.helpers.crudlist.CrudListItemBox;
import cz.martlin.mgt.gui.helpers.crudlist.CrudListView;
import cz.martlin.mgt.gui.helpers.crudlist.CrudListViewHelpers;
import cz.martlin.mgt.gui.helpers.crudlist.ICrudListViewDataControlFactory;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Standalone entry point for manually exercising and visually testing {@link CrudListView}'s
 * drag-and-drop reordering, editing, removal and creation. Shows {@code CrudListViewDemoApp.fxml},
 * with this app as its controller, over a handful of sample items. Lives under {@code src/test}, so
 * it is not part of the real application's module and must be run via
 * {@code mvnw test-compile exec:java@crudlist-demo} rather than directly from the
 * {@code cz.martlin.mgt.gui} module.
 */
public class CrudListViewDemoApp extends Application {

    private static final String WINDOW_TITLE = "CrudListView demo";
    private static final double INITIAL_WIDTH = 300;
    private static final double INITIAL_HEIGHT = 400;

    private final ObservableList<String> sampleItems = FXCollections.observableArrayList(
            "First item", "Second item", "Third item", "Fourth item", "Fifth item");

    @Override
    public void start(Stage stage) throws Exception {
        JavaFxUtils.showScene(stage, this, INITIAL_WIDTH, INITIAL_HEIGHT, WINDOW_TITLE);
    }

    /**
     * Logs the changes of the sample items; called automatically once the FXML fields are injected.
     */
    @FXML
    private void initialize() {
        sampleItems.addListener((ListChangeListener<String>) c -> {
            System.out.println("Items changed to: " + sampleItems);
        });
    }

    /**
     * Returns the items to show, referenced from the FXML as {@code $controller.sampleItems}.
     *
     * @return the sample items
     */
    public ObservableList<String> getSampleItems() {
        return sampleItems;
    }

    /**
     * Returns the factory of the controls showing the items, referenced from the FXML as
     * {@code $controller.cellDataControlFactory}.
     *
     * @return the cell data control factory
     */
    public ICrudListViewDataControlFactory<String, TextField> getCellDataControlFactory() {
        return (view, item, element, helpers) -> createCellDataControl(element, item, helpers);
    }

    /**
     * Launches the demo.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Creates the text field editing a single item.
     */
    private TextField createCellDataControl(String element, CrudListItemBox<String, TextField> item, CrudListViewHelpers<String, TextField> helpers) {
        TextField textfield = new TextField(element);

        textfield.textProperty().addListener((observable, oldValue, newValue) -> {
            helpers.changeItem(item, newValue);
        });

        return textfield;
    }

}
