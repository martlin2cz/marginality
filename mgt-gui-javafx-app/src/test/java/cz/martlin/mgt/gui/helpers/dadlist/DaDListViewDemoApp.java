package cz.martlin.mgt.gui.helpers.dadlist;

import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import java.util.function.BiFunction;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

/**
 * Standalone entry point for manually exercising and visually testing {@link DaDListView}'s
 * drag-and-drop reordering. Shows {@code DaDListViewDemoApp.fxml}, with this app as its controller,
 * over a handful of sample items. Lives under {@code src/test}, so it is not part of the real
 * application's module and must be run via {@code mvnw test-compile exec:java@testing-demo-app}
 * rather than directly from the {@code cz.martlin.mgt.gui} module.
 */
public class DaDListViewDemoApp extends Application {

    private static final String WINDOW_TITLE = "DaDListView demo";
    private static final double INITIAL_WIDTH = 600;
    private static final double INITIAL_HEIGHT = 400;

    private final ObservableList<String> sampleItems = FXCollections.observableArrayList(
            "First item", "Second item", "Third item", "Fourth item", "Fifth item");

    @FXML
    private DaDListView<String, Label> dadListView;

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
            System.out.println("Sample items changed to: " + sampleItems);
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
     * Returns the cell control factory to use, referenced from the FXML as {@code
     * $controller.cellControlFactory}.
     *
     * @return the cell control factory
     */
    public BiFunction<ListView<String>, String, Label> getCellControlFactory() {
        return (view, element) -> createCellControl(element);
    }

    /**
     * Creates the control showing a single item.
     */
    private Label createCellControl(String element) {
        return new Label(element);
    }

    /**
     * Launches the demo.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        DaDListViewDemoApp.launch(args);
    }

}
