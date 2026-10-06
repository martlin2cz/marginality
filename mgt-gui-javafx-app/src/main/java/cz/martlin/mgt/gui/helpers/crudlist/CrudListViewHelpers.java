package cz.martlin.mgt.gui.helpers.crudlist;

import javafx.collections.ObservableList;
import javafx.scene.Node;

/**
 * The operations the parts of a {@link CrudListView} (the item boxes and the "add new" row) use to
 * create, update and delete its items. Every operation is applied directly to the view's
 * {@link CrudListView#getItems() items}.
 *
 * @param <E> the model item type
 * @param <CLN> the type of the host's data control
 */
public final class CrudListViewHelpers<E, CLN extends Node> {

    private final CrudListView<E, CLN> view;

    /**
     * Creates the helpers operating on the items of the given view.
     */
    CrudListViewHelpers(CrudListView<E, CLN> view) {
        this.view = view;
    }


    /**
     * Appends the given item to the end of the list of the view.
     *
     * @param newItem the item to add the end
     **/
    public void addItem(E newItem) {
        ObservableList<E> items = view.getItems();
        items.add(newItem);
    }

    /**
     * Removes the item rendered by the given box from the list of the view.
     *
     * @param itemBox the item box which to remove
     * */
    public void removeItem(CrudListItemBox<E, CLN> itemBox) {
        int index = itemBox.getIndex();

        ObservableList<E> items = view.getItems();
        items.remove(index);
    }

    /**
     * Replaces the item rendered by the given box in the list of the view by the given new value.
     *
     * @param itemBox the item box which to replace
     * @param newValue the new value to replace the item with
     * */
    public void changeItem(CrudListItemBox<E, CLN> itemBox, E newValue) {
        int index = itemBox.getIndex();

        ObservableList<E> items = view.getItems();
        items.set(index, newValue);
    }
}
