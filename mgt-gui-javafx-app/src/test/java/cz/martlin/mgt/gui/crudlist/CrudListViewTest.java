package cz.martlin.mgt.gui.crudlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import cz.martlin.mgt.gui.helpers.crudlist.CrudListItemBox;
import cz.martlin.mgt.gui.helpers.crudlist.CrudListView;
import cz.martlin.mgt.gui.testing.JavaFxTestExtension;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.input.DragEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.PickResult;
import javafx.scene.input.TransferMode;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * JavaFX test for the {@link CrudListView} demo ({@code CrudListViewDemoApp.fxml} with {@link
 * CrudListViewDemoApp}): loads the actual FXML, shows it on the off-screen stage provided by
 * {@link JavaFxTestExtension} and verifies the FXML-declared widget is populated and adds, removes,
 * edits and reorders its items, through the controls of the actually rendered cells.
 */
@ExtendWith(JavaFxTestExtension.class)
class CrudListViewTest {

    private static final List<String> SAMPLE_ITEMS = List.of(
            "First item", "Second item", "Third item", "Fourth item", "Fifth item");
    private static final String WINDOW_TITLE = "CrudListView test";
    private static final double INITIAL_WIDTH = 300;
    private static final double INITIAL_HEIGHT = 400;

    @Test
    void testLoad(Stage stage) {
        CrudListView<String, TextField> crudListView = showDemo(stage);

        List<String> actualItems = crudListView.getItems();
        assertEquals(SAMPLE_ITEMS, actualItems);

        TextField firstTextField = findTextField(crudListView, 0);
        String actualFirstText = firstTextField.getText();
        assertEquals("First item", actualFirstText);

        TextField lastTextField = findTextField(crudListView, SAMPLE_ITEMS.size() - 1);
        String actualLastText = lastTextField.getText();
        assertEquals("Fifth item", actualLastText);
    }

    @Test
    void testAddItem(Stage stage) {
        CrudListView<String, TextField> crudListView = showDemo(stage);

        TextField addTextField = findAddTextField(crudListView);
        addTextField.setText("New item");

        Button addButton = findAddButton(crudListView);
        addButton.fire();

        List<String> expectedItems = List.of(
                "First item", "Second item", "Third item", "Fourth item", "Fifth item", "New item");
        List<String> actualItems = crudListView.getItems();
        assertEquals(expectedItems, actualItems);

        TextField actualAddTextField = findAddTextField(crudListView);
        String actualAddText = actualAddTextField.getText();
        assertNull(actualAddText); // reset to a fresh control, created for the null value
    }

    @Test
    void testAddItemWithoutValue(Stage stage) {
        CrudListView<String, TextField> crudListView = showDemo(stage);

        Button addButton = findAddButton(crudListView);
        addButton.fire();

        List<String> actualItems = crudListView.getItems();
        assertEquals(SAMPLE_ITEMS, actualItems);
    }

    @Test
    void testRemoveSecondItem(Stage stage) {
        CrudListView<String, TextField> crudListView = showDemo(stage);

        Button removeButton = findRemoveButton(crudListView, 1);
        removeButton.fire();

        List<String> expectedItems = List.of("First item", "Third item", "Fourth item", "Fifth item");
        List<String> actualItems = crudListView.getItems();
        assertEquals(expectedItems, actualItems);
    }

    @Test
    void testEditThirdItem(Stage stage) {
        CrudListView<String, TextField> crudListView = showDemo(stage);

        TextField textField = findTextField(crudListView, 2);
        textField.setText("Changed item");

        List<String> expectedItems = List.of(
                "First item", "Second item", "Changed item", "Fourth item", "Fifth item");
        List<String> actualItems = crudListView.getItems();
        assertEquals(expectedItems, actualItems);
    }

    @Test
    void testDragSecondItemBelowThird(Stage stage) {
        CrudListView<String, TextField> crudListView = showDemo(stage);
        ListCell<String> sourceCell = findCell(crudListView, 1);
        ListCell<String> targetCell = findCell(crudListView, 2);

        fireDragDetected(sourceCell);
        fireDragOverAndDroppedBelowMiddle(sourceCell, targetCell);

        List<String> expectedItems = List.of(
                "First item", "Third item", "Second item", "Fourth item", "Fifth item");
        List<String> actualItems = crudListView.getItems();
        assertEquals(expectedItems, actualItems);
    }

    /**
     * Loads the demo FXML, shows it on the given stage and lays it out, so the list view has
     * actually rendered its cells.
     */
    private CrudListView<String, TextField> showDemo(Stage stage) {
        CrudListViewDemoApp demoApp = new CrudListViewDemoApp();
        JavaFxUtils.showScene(stage, demoApp, INITIAL_WIDTH, INITIAL_HEIGHT, WINDOW_TITLE);

        Scene scene = stage.getScene();
        Parent root = scene.getRoot();

        root.applyCss();
        root.layout();

        @SuppressWarnings("unchecked")
        CrudListView<String, TextField> crudListView = (CrudListView<String, TextField>) root.lookup("#crudListView");
        return crudListView;
    }

    /** Finds the rendered, visible cell currently showing the item at the given index. */
    private ListCell<String> findCell(CrudListView<String, TextField> crudListView, int index) {
        for (Node node : crudListView.lookupAll(".list-cell")) {
            @SuppressWarnings("unchecked")
            ListCell<String> cell = (ListCell<String>) node;
            if (cell.isVisible() && !cell.isEmpty() && cell.getIndex() == index) {
                return cell;
            }
        }
        throw new AssertionError("No rendered cell for index " + index);
    }

    /** Finds the item box rendered in the cell currently showing the item at the given index. */
    @SuppressWarnings("unchecked")
    private CrudListItemBox<String, TextField> findItemBox(CrudListView<String, TextField> crudListView, int index) {
        ListCell<String> cell = findCell(crudListView, index);
        return (CrudListItemBox<String, TextField>) cell.getGraphic();
    }

    /** Finds the demo's text field rendering the item at the given index. */
    private TextField findTextField(CrudListView<String, TextField> crudListView, int index) {
        CrudListItemBox<String, TextField> itemBox = findItemBox(crudListView, index);
        return (TextField) itemBox.getCenter();
    }

    /** Finds the remove button of the item at the given index. */
    private Button findRemoveButton(CrudListView<String, TextField> crudListView, int index) {
        CrudListItemBox<String, TextField> itemBox = findItemBox(crudListView, index);
        return (Button) itemBox.getRight();
    }

    /** Finds the text field of the trailing "add new" widget. */
    private TextField findAddTextField(CrudListView<String, TextField> crudListView) {
        Node addNewItem = crudListView.lookup(".add-new-list-view-item");
        return (TextField) addNewItem.lookup(".text-field");
    }

    /** Finds the add button of the trailing "add new" widget. */
    private Button findAddButton(CrudListView<String, TextField> crudListView) {
        Node addNewItem = crudListView.lookup(".add-new-list-view-item");
        return (Button) addNewItem.lookup(".button");
    }

    private void fireDragDetected(ListCell<String> sourceCell) {
        PickResult pickResult = new PickResult(sourceCell, 0, 0);
        MouseEvent event = new MouseEvent(MouseEvent.DRAG_DETECTED,
                0, 0, 0, 0, MouseButton.PRIMARY, 1,
                false, false, false, false,
                true, false, false,
                false, false, false,
                pickResult);

        try {
            sourceCell.getOnDragDetected().handle(event);
        } catch (IllegalStateException expected) {
            // JavaFX refuses to start a real native drag session outside of a genuine
            // DRAG_DETECTED dispatch; by this point the production handler has already recorded
            // the drag's source index (see DaDReorderSupport#onDragDetected), which is all this
            // simulated test needs.
        }
    }

    private void fireDragOverAndDroppedBelowMiddle(ListCell<String> sourceCell, ListCell<String> targetCell) {
        double belowMiddleY = targetCell.getHeight() - 1;
        fireDragOverAndDropped(sourceCell, targetCell, belowMiddleY);
    }

    private void fireDragOverAndDropped(ListCell<String> sourceCell, ListCell<String> targetCell, double y) {
        PickResult overPickResult = new PickResult(targetCell, 0, y);
        DragEvent overEvent = new DragEvent(DragEvent.DRAG_OVER, null, 0, y, 0, 0,
                TransferMode.MOVE, sourceCell, targetCell, overPickResult);
        targetCell.getOnDragOver().handle(overEvent);

        PickResult droppedPickResult = new PickResult(targetCell, 0, y);
        DragEvent droppedEvent = new DragEvent(DragEvent.DRAG_DROPPED, null, 0, y, 0, 0,
                TransferMode.MOVE, sourceCell, targetCell, droppedPickResult);
        targetCell.getOnDragDropped().handle(droppedEvent);
    }

}
