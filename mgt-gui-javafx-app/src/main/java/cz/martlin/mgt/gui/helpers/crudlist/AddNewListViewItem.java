package cz.martlin.mgt.gui.helpers.crudlist;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

/**
 * Standalone widget with an add button, appending a new item to a {@link CrudListView} (via its
 * {@link CrudListViewHelpers}) when activated. Added once, below the wrapped {@code
 * DaDListView}, by its owning {@link CrudListView}. The new item is then rendered and edited by the
 * same data control factory as every other item; this widget provides no editing UI itself.
 *
 * @param <E> the model item type
 * @param <CLN> the type of the host's data control
 */
public final class AddNewListViewItem<E, CLN extends Node> extends BorderPane {

    /**
     * CSS style class applied to every instance, for default and host-overridable styling.
     */
    private static final String STYLE_CLASS = "add-new-list-view-item";

    /**
     * Text of the add button.
     */
    private static final String ADD_BUTTON_TEXT = "+ Add new item";

    /**
     * The button appending a new item to the list when activated.
     */
    private final Button addButton;


    /**
     * Builds the widget, asking the given helpers to add the new items.
     */
    public AddNewListViewItem(CrudListViewHelpers<E, CLN> helpers) {
        this.addButton = createAddButton(helpers);

        getStyleClass().add(STYLE_CLASS);
        setRight(addButton);
    }

    /**
     * Builds the add button, wired to append a new item on activation.
     */
    private Button createAddButton(CrudListViewHelpers<E, CLN> helpers) {
        Button button = new Button(ADD_BUTTON_TEXT);
        button.setOnAction((e) -> addButonClicked(helpers));
        return button;
    }

    /** Handles the add button's activation. */
    private <E> void addButonClicked(CrudListViewHelpers<E, CLN> helpers) {
        E newItem = (E) null; //TODO initialise?
        helpers.addItem(newItem);
    }

}