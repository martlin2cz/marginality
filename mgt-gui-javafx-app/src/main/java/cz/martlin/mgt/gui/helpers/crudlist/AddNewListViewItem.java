package cz.martlin.mgt.gui.helpers.crudlist;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;

/**
 * Standalone "add new" row of a {@link CrudListView}: the host's data control editing the new item
 * (produced by the same {@link ICrudListViewDataControlFactory} as every other item, starting with
 * {@code null}) and an add button. Added once, below the wrapped {@code DaDListView}, by its
 * owning {@link CrudListView}.
 *
 * <p>The data control sets the edited value on every change; this row just keeps it. On the add
 * button click, it appends the value (if any) to the list, via the host's {@link
 * CrudListViewHelpers}, and resets to a fresh, empty data control.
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
     * CSS style class applied to the data control.
     */
    private static final String DATA_CONTROL_STYLE_CLASS = "add-new-list-view-item-data-control";

    /**
     * CSS style class applied to the add button.
     */
    private static final String ADD_BUTTON_STYLE_CLASS = "add-new-list-view-item-add-button";

    /**
     * Text of the add button.
     */
    private static final String ADD_BUTTON_TEXT = "+";

    /**
     * The host CrudListView.
     */
    private final CrudListView<E, CLN> view;

    /**
     * The helpers of the host CrudListView, used to append the new items.
     */
    private final CrudListViewHelpers<E, CLN> helpers;

    /**
     * The new item, as edited by the data control; {@code null} if none (yet).
     */
    private final ObjectProperty<E> value;

    /**
     * The button appending the new item to the list when activated.
     */
    private final Button addButton;

    /**
     * The host's data control factory, or {@code null} if not set (yet).
     */
    private ICrudListViewDataControlFactory<E, CLN> dataControlFactory;

    /**
     * Builds the widget, adding the new items to the given view via the given helpers.
     */
    public AddNewListViewItem(CrudListView<E, CLN> view, CrudListViewHelpers<E, CLN> helpers) {
        this.view = view;
        this.helpers = helpers;
        this.value = new SimpleObjectProperty<>(this, "value");
        this.addButton = createAddButton();

        getStyleClass().add(STYLE_CLASS);

        setRight(addButton);
        BorderPane.setAlignment(addButton, Pos.CENTER_RIGHT);
        BorderPane.setMargin(addButton, CrudListView.BUTTON_MARGIN);
    }

    /**
     * Sets the host's data control factory and (re)creates the data control editing the new item in
     * the center of this widget (or removes it, if the factory is {@code null}).
     */
    public void setCellControlFactory(ICrudListViewDataControlFactory<E, CLN> dataControlFactory) {
        this.dataControlFactory = dataControlFactory;

        reset();
    }

    /**
     * Drops the new item and replaces the data control by a fresh one.
     */
    private void reset() {
        value.set(null);

        if (dataControlFactory == null) {
            setCenter(null);
            return;
        }

        CLN dataControl = dataControlFactory.createControl(view, value);
        dataControl.getStyleClass().add(DATA_CONTROL_STYLE_CLASS);
        setCenter(dataControl);
        BorderPane.setAlignment(dataControl, Pos.CENTER_LEFT);
    }

    /**
     * Builds the add button, wired to append the new item on activation.
     */
    private Button createAddButton() {
        Button button = new Button(ADD_BUTTON_TEXT);
        button.getStyleClass().add(ADD_BUTTON_STYLE_CLASS);

        button.setOnAction(e -> addButtonClicked());

        return button;
    }

    /** Handles the add button's activation: appends the new item, if any, and resets. */
    private void addButtonClicked() {
        E newItem = value.get();
        if (newItem == null) {
            return;
        }

        helpers.addItem(newItem);

        reset();
    }

}
