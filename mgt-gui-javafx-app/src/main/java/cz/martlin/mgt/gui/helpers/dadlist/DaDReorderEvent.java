package cz.martlin.mgt.gui.helpers.dadlist;

import javafx.event.Event;
import javafx.event.EventType;

/**
 * Fired by a {@link DaDListView} right after a drag-and-drop reorder is applied to its items list.
 * Handled via {@link DaDListView#setOnReorder}, or in FXML via {@code onReorder="#handlerMethod"}.
 */
public final class DaDReorderEvent extends Event {

    /** The only type of this event. */
    public static final EventType<DaDReorderEvent> REORDER = new EventType<>(Event.ANY, "DAD_REORDER");

    /** The index the item was dragged from. */
    private final int fromIndex;

    /** The index the item was dropped at. */
    private final int toIndex;

    /**
     * Builds the event.
     *
     * @param fromIndex the index the item was dragged from
     * @param toIndex the index the item was dropped at
     */
    public DaDReorderEvent(int fromIndex, int toIndex) {
        super(REORDER);
        this.fromIndex = fromIndex;
        this.toIndex = toIndex;
    }

    /**
     * Returns the index the item was dragged from.
     *
     * @return the source index
     */
    public int getFromIndex() {
        return fromIndex;
    }

    /**
     * Returns the index the item was dropped at.
     *
     * @return the target index
     */
    public int getToIndex() {
        return toIndex;
    }

}
