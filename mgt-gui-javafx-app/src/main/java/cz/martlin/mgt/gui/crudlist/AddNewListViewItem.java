package cz.martlin.mgt.gui.crudlist;

import java.util.function.Supplier;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

/**
 * Standalone widget appending a brand-new item to a {@link CrudListView}'s items list when
 * activated. Added once, below the wrapped {@code DaDListView}, by its owning {@link
 * CrudListView}. The newly-appended item is then rendered and edited in place by the exact same
 * cell factory every other item uses, exactly like any item added any other way — this widget only
 * ever appends a blank item, it does not itself provide any editing UI.
 *
 * @param <E> the model item type
 */
public final class AddNewListViewItem<E> extends HBox {

    /** CSS style class applied to every instance, for default and host-overridable styling. */
    private static final String STYLE_CLASS = "add-new-list-view-item";

    /** Text of the add button. */
    private static final String ADD_BUTTON_TEXT = "+ Add new item";

    /** The button appending a new item to {@link #items} when activated. */
    private final Button addButton;

    /** The live list new items are appended to. */
    private final ObservableList<E> items;

    /**
     * Builds the widget.
     *
     * @param items the live list to append new items to
     */
    public AddNewListViewItem(ObservableList<E> items) {
        this.items = items;
        this.addButton = createAddButton();

        getStyleClass().add(STYLE_CLASS);
        getChildren().add(addButton);
    }

    /**
     * Builds the add button, wired to append a new item on activation.
     */
    private Button createAddButton() {
        Button button = new Button(ADD_BUTTON_TEXT);
        button.setOnAction(event -> addItem());
        return button;
    }

    /**
     * Appends a new item to {@link #items}. The new item is always {@code null}, and the host cell
     * factory must be able to handle that gracefully (e.g. by rendering an empty text field for
     * editing).
     */
    private void addItem() {
        items.add(null);
    }

}
