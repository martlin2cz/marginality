package cz.martlin.mgt.gui.helpers.crudlist;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.layout.BorderPane;

/**
 * The node rendering a single item of a {@link CrudListView}: the host's data control (produced by
 * the {@link ICrudListViewDataControlFactory}) in the center and a remove button at the right end.
 * Built anew each time a cell renders an item, so it holds just that one item.
 *
 * @param <E> the model item type
 * @param <CLN> the type of the host's data control
 */
public final class CrudListItemBox<E, CLN extends Node> extends BorderPane {

    /** CSS style class applied to every instance, for default and host-overridable styling. */
    private static final String STYLE_CLASS = "crud-list-view-item";

    /** CSS style class applied to the data control. */
    private static final String DATA_CONTROL_STYLE_CLASS = "crud-list-view-data-control";

    /** CSS style class applied to the remove button. */
    private static final String REMOVE_BUTTON_STYLE_CLASS = "crud-list-view-item-remove-button";

    /** Text of the per-item remove button. */
    private static final String REMOVE_BUTTON_TEXT = "✕";

    /** The list view this box renders an item of. */
    private final CrudListView<E, CLN> view;


    /** The model item this box represents. */
    private final E value;

    /** The host's data control rendering the item, produced by the data control factory. */
    private CLN cellContent;

    /** The button removing this item from the list when activated. */
    private Button removeButton;

    /**
     * Builds the box for the given item of the given list view, with its data control produced by
     * the given factory.
     */
    public CrudListItemBox(CrudListView<E, CLN> view, E value, ICrudListViewDataControlFactory<E, CLN> innerCellControlFactory) {
        this.view = view;
        this.value = value;

        CrudListViewHelpers<E, CLN> helpers = view.getHelpers();
        this.cellContent = createDataControl(view, value, innerCellControlFactory, helpers);
        this.removeButton = createRemoveButton(helpers);

        setCenter(cellContent);
        setRight(removeButton);

        BorderPane.setAlignment(cellContent, Pos.CENTER_LEFT);
        BorderPane.setAlignment(removeButton, Pos.CENTER_RIGHT);

        getStyleClass().add(STYLE_CLASS);
    }

    /**
     * Creates the data control for the item, using the provided factory and callbacks.
     */
    private CLN createDataControl(CrudListView<E, CLN> view, E value, ICrudListViewDataControlFactory<E, CLN> innerCellControlFactory, CrudListViewHelpers<E, CLN> helpers) {
        CLN control = innerCellControlFactory.createControl(view, this, value, helpers);
        control.getStyleClass().add(DATA_CONTROL_STYLE_CLASS);
        return control;
    }

    /** Returns the model item this box represents. */
    public E getValue() {
        return value;
    }

    /**
     * Returns the index of the item this box currently renders, as reported by its owning
     * {@link ListCell} (the nearest cell among its ancestors); or {@code -1} if it's not within any.
     */
    public int getIndex() {
        Node node = getParent();
        while (node != null) {
            if (node instanceof ListCell<?> cell) {
                return cell.getIndex();
            }
            node = node.getParent();
        }
        return -1;
    }

    /** Builds the remove button, asking the callbacks to remove this item when activated. */
    private Button createRemoveButton(CrudListViewHelpers<E, CLN> helpers) {
        Button button = new Button(REMOVE_BUTTON_TEXT);
        button.setOnAction(e -> removeClicked(helpers));

        return button;
    }

    /** Handles the remove button's activation. */
    private void removeClicked(CrudListViewHelpers<E, CLN> helpers) {
        helpers.removeItem(this);
    }

}
