package cz.martlin.mgt.gui.helpers.dadlist;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import cz.martlin.mgt.gui.testing.JavaFxTestExtension;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.DragEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.PickResult;
import javafx.scene.input.TransferMode;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * JavaFX test for the {@link DaDListView}: shows it, over sample items, on the off-screen stage
 * provided by {@link JavaFxTestExtension} and verifies the widget is populated and reorders its
 * items on a simulated drag-and-drop, through the handlers installed on the actually rendered cells.
 */
@ExtendWith(JavaFxTestExtension.class)
class DaDListViewTest {

    private static final List<String> SAMPLE_ITEMS = List.of(
            "First item", "Second item", "Third item", "Fourth item", "Fifth item");
    private static final String WINDOW_TITLE = "DaDListView test";
    private static final double INITIAL_WIDTH = 300;
    private static final double INITIAL_HEIGHT = 400;

    @Test
    void testLoad(Stage stage) {
        DaDListView<String, Label> dadListView = showDemo(stage);

        List<String> actualItems = dadListView.getItems();
        assertEquals(SAMPLE_ITEMS, actualItems);

        ListCell<String> firstCell = findCell(dadListView, 0);
        String actualFirstItem = firstCell.getItem();
        assertEquals("First item", actualFirstItem);

        ListCell<String> lastCell = findCell(dadListView, SAMPLE_ITEMS.size() - 1);
        String actualLastItem = lastCell.getItem();
        assertEquals("Fifth item", actualLastItem);
    }

    @Test
    void testDragSecondItemBelowThird(Stage stage) {
        DaDListView<String, Label> dadListView = showDemo(stage);
        ListCell<String> sourceCell = findCell(dadListView, 1);
        ListCell<String> targetCell = findCell(dadListView, 2);

        fireDragDetected(sourceCell);
        fireDragOverAndDroppedBelowMiddle(sourceCell, targetCell);

        List<String> expectedItems = List.of(
                "First item", "Third item", "Second item", "Fourth item", "Fifth item");
        List<String> actualItems = dadListView.getItems();
        assertEquals(expectedItems, actualItems);
    }

    @Test
    void testDragFourthItemAboveFirst(Stage stage) {
        DaDListView<String, Label> dadListView = showDemo(stage);
        ListCell<String> sourceCell = findCell(dadListView, 3);
        ListCell<String> targetCell = findCell(dadListView, 0);

        fireDragDetected(sourceCell);
        fireDragOverAndDroppedAboveMiddle(sourceCell, targetCell);

        List<String> expectedItems = List.of(
                "Fourth item", "First item", "Second item", "Third item", "Fifth item");
        List<String> actualItems = dadListView.getItems();
        assertEquals(expectedItems, actualItems);
    }

    /**
     * Creates the widget, shows it on the given stage and lays it out, so the list view has
     * actually rendered its cells.
     */
    private DaDListView<String, Label> showDemo(Stage stage) {
        DaDListView<String, Label> root = createTestingInstance();

        JavaFxUtils.showScene(stage, root, INITIAL_WIDTH, INITIAL_HEIGHT, WINDOW_TITLE);

        root.applyCss();
        root.layout();

        return root;
    }

    private static DaDListView<String, Label> createTestingInstance() {
        DaDListView<String, Label> root = new DaDListView<String, Label>();

        root.setCellControlFactory((e, v) -> new Label(v));
        root.setItems(FXCollections.observableArrayList(SAMPLE_ITEMS));

        return root;
    }

    /**
     * Finds the rendered, visible cell currently showing the item at the given index.
     *
     * @param dadListView the widget to search in
     * @param index the item index
     * @return the cell
     */
    private ListCell<String> findCell(DaDListView<String, Label> dadListView, int index) {
        ListView<String> listView = dadListView.getListView();
        for (Node node : listView.lookupAll(".list-cell")) {
            @SuppressWarnings("unchecked")
            ListCell<String> cell = (ListCell<String>) node;
            if (cell.isVisible() && !cell.isEmpty() && cell.getIndex() == index) {
                return cell;
            }
        }
        throw new AssertionError("No rendered cell for index " + index);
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

    private void fireDragOverAndDroppedAboveMiddle(ListCell<String> sourceCell, ListCell<String> targetCell) {
        double aboveMiddleY = 1;
        fireDragOverAndDropped(sourceCell, targetCell, aboveMiddleY);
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
