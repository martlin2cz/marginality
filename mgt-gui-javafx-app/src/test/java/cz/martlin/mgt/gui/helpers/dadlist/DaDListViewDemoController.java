package cz.martlin.mgt.gui.helpers.dadlist;


import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.function.BiFunction;

/**
 * Controller for the {@link DaDListView} demo scene: configures the FXML-declared {@code
 * DaDListView<String, Label>} over a handful of sample items, for manually exercising and visually
 * verifying drag-and-drop reordering.
 */
public class DaDListViewDemoController {

    private static final double ITEM_CELL_HEIGHT = 32.0;

    private final ObservableList<String> sampleItems = FXCollections.observableArrayList(
            "First item", "Second item", "Third item", "Fourth item", "Fifth item");

    @FXML
    private DaDListView<String, Label> dadListView;

    /**
     * Configures what the FXML can't; called automatically once the FXML fields are injected.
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
     * Returns the cell factory to use, referenced from the FXML as {@code
     * $controller.cellFactory}.
     *
     * @return the cell factory
     */
    public IDaDListCellControlFactory<String, Label> getCellControlFactory() {
        return (view, element) -> createCellControl(element);
    }

    private Label createCellControl(String element) {
        return new Label(element);
    }

}
