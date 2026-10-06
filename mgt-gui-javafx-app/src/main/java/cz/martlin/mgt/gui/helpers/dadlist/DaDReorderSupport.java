package cz.martlin.mgt.gui.helpers.dadlist;

import javafx.collections.ObservableList;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;

/**
 * Drag-and-drop reordering engine behind {@link DaDListView}: decorates cells produced by the
 * host's cell factory with drag handlers so that a whole cell is its own drag handle, positions a
 * {@link DaDListViewDropPlaceholder} over the boundary where the dragged item would land, and
 * mutates the list view's current items on drop (read live, so the items list may be replaced at
 * any time).
 *
 * <p>Uses the native JavaFX {@link Dragboard}/{@link TransferMode#MOVE} gesture purely as the
 * mechanism to receive drag events; the dragged item's source index is tracked via a plain field
 * ({@link #dragSourceIndex}) on this instance rather than marshaled through the dragboard's
 * content, so two independent {@link DaDListView}s visible at once cannot misinterpret each
 * other's drags (see {@link #isAcceptableSource}).
 *
 * @param <E> the model item type of the list being reordered
 */
final class DaDReorderSupport<E> {

    /** Dummy dragboard content: the real source index is tracked via {@link #dragSourceIndex}. */
    private static final String DRAG_CONTENT_MARKER = "dad-list-view";

    /** CSS style class applied to a cell for as long as it's the one being dragged. */
    private static final String DRAGGING_STYLE_CLASS = "dad-list-view-cell-dragging";

    /** The wrapped list view whose cells get decorated with drag handlers. */
    private final ListView<E> listView;

    /** The overlay node shown, positioned and hidden while a drag is in progress. */
    private final DaDListViewDropPlaceholder placeholder;

    /** The pane {@link #placeholder} lives in, used for coordinate translation. */
    private final Pane overlayPane;

    /** Index the current drag started from, or {@code -1} if no drag is in progress. */
    private int dragSourceIndex = -1;

    /**
     * Builds the support for the given list view (whose cells get decorated and items reordered),
     * showing the given placeholder within the given overlay pane.
     */
    public DaDReorderSupport(ListView<E> listView, DaDListViewDropPlaceholder placeholder, Pane overlayPane) {
        this.listView = listView;
        this.placeholder = placeholder;
        this.overlayPane = overlayPane;

        listView.setOnDragExited(event -> hidePlaceholder());
    }

    /**
     * Attaches the drag handlers to the given cell, making the whole cell its own drag handle.
     * Called once per cell instance, from within the list view's cell factory.
     */
    public void decorate(ListCell<E> cell) {
        cell.setOnDragDetected(event -> onDragDetected(cell, event));
        cell.setOnDragOver(event -> onDragOver(cell, event));
        cell.setOnDragDropped(event -> onDragDropped(cell, event));
        cell.setOnDragDone(event -> onDragDone(cell, event));
    }

    /**
     * Starts a drag from the given cell, recording its index and arming a dummy dragboard whose
     * only purpose is to make JavaFX deliver the subsequent drag events.
     */
    private void onDragDetected(ListCell<E> cell, MouseEvent event) {
        if (cell.isEmpty()) {
            return;
        }

        dragSourceIndex = cell.getIndex();
        Dragboard dragboard = cell.startDragAndDrop(TransferMode.MOVE);
        ClipboardContent content = new ClipboardContent();
        content.putString(DRAG_CONTENT_MARKER);
        dragboard.setContent(content);
        cell.getStyleClass().add(DRAGGING_STYLE_CLASS);
        event.consume();
    }

    /**
     * Accepts the drag if it originated from this widget and repositions the placeholder over the
     * hovered cell's near edge.
     */
    private void onDragOver(ListCell<E> cell, DragEvent event) {
        if (isAcceptableSource(event)) {
            event.acceptTransferModes(TransferMode.MOVE);
            boolean above = cell.isEmpty() || isAboveMiddle(cell, event.getY());
            showPlaceholder(cell, above);
        }
        event.consume();
    }

    /**
     * Completes a drop originating from this widget: computes the final insertion index and
     * applies it to the list view's items.
     */
    private void onDragDropped(ListCell<E> cell, DragEvent event) {
        boolean success = false;
        if (isAcceptableSource(event)) {
            int hoveredIndex = resolveHoveredIndex(cell);
            boolean above = cell.isEmpty() || isAboveMiddle(cell, event.getY());
            int insertIndex = computeInsertIndex(dragSourceIndex, hoveredIndex, above);
            moveItem(dragSourceIndex, insertIndex);
            success = true;
        }
        hidePlaceholder();
        event.setDropCompleted(success);
        event.consume();
    }

    /**
     * Resets the drag state once a drag started from the given cell ends, regardless of outcome
     * (dropped, cancelled, or released outside the application entirely).
     */
    private void onDragDone(ListCell<E> cell, DragEvent event) {
        cell.getStyleClass().remove(DRAGGING_STYLE_CLASS);
        dragSourceIndex = -1;
        hidePlaceholder();
    }

    /**
     * Tells whether a drag event originated from a cell of this exact list view, so two
     * independent {@link DaDListView}s can't misinterpret each other's drags.
     */
    private boolean isAcceptableSource(DragEvent event) {
        Object source = event.getGestureSource();
        return dragSourceIndex >= 0
                && source instanceof ListCell<?> sourceCell
                && sourceCell.getListView() == listView;
    }

    /**
     * Resolves the item index a hovered cell corresponds to: its index, or the items' size if the
     * cell is empty (past the last item).
     */
    private int resolveHoveredIndex(ListCell<E> cell) {
        ObservableList<E> items = listView.getItems();
        return cell.isEmpty() ? items.size() : cell.getIndex();
    }

    /** Tells whether a given vertical offset (in the cell's coordinates) falls in its upper half. */
    private boolean isAboveMiddle(ListCell<E> cell, double localY) {
        return localY < cell.getHeight() / 2;
    }

    /**
     * Positions, sizes and shows {@link #placeholder} at the boundary of the given cell, computed
     * fresh from the cell's current on-screen bounds so it stays correct across scrolling and cell
     * recycling.
     */
    private void showPlaceholder(ListCell<E> cell, boolean above) {
        Bounds local = cell.getBoundsInLocal();
        Point2D topLeft = overlayPane.sceneToLocal(cell.localToScene(local.getMinX(), local.getMinY()));
        Point2D bottomRight = overlayPane.sceneToLocal(cell.localToScene(local.getMaxX(), local.getMaxY()));

        double width = bottomRight.getX() - topLeft.getX();
        double edgeY = above ? topLeft.getY() : bottomRight.getY();
        double barY = edgeY - placeholder.prefHeight(-1) / 2;

        placeholder.relocate(topLeft.getX(), barY);
        placeholder.resize(width, placeholder.prefHeight(-1));
        placeholder.setVisible(true);
    }

    /** Hides {@link #placeholder}, e.g. once a drag ends or leaves {@link #listView} entirely. */
    private void hidePlaceholder() {
        placeholder.setVisible(false);
    }

    /**
     * Moves an item within the list view's items (a plain remove+add, observable by anyone
     * listening to that list). A no-op if the item would end up back where it started.
     */
    private void moveItem(int fromIndex, int insertIndex) {
        if (fromIndex == insertIndex) {
            return;
        }

        ObservableList<E> items = listView.getItems();
        E moved = items.remove(fromIndex);
        items.add(insertIndex, moved);
    }

    /**
     * Computes where a dragged item ends up once dropped, given the index it started at and where
     * it was dropped.
     *
     * @param fromIndex the index the item was dragged from
     * @param hoveredIndex the index of the cell the drop happened on (or the list size, if dropped
     *     past the last item)
     * @param above whether the drop happened on the upper half of the hovered cell
     * @return the index the item should be inserted at after being removed from {@code fromIndex}
     */
    public static int computeInsertIndex(int fromIndex, int hoveredIndex, boolean above) {
        int targetIndex = above ? hoveredIndex : hoveredIndex + 1;
        return fromIndex < targetIndex ? targetIndex - 1 : targetIndex;
    }

}
