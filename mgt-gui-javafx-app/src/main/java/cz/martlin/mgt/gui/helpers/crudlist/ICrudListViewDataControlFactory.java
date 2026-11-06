package cz.martlin.mgt.gui.helpers.crudlist;

import javafx.beans.property.ObjectProperty;
import javafx.scene.Node;

/**
 * A factory producing the host's data control: the node rendering (and possibly editing) a model
 * item in a {@link CrudListView}. The produced node is placed either into an item's
 * {@link CrudListItemBox}, next to its remove button, or into the {@link AddNewListViewItem}, next
 * to its add button.
 *
 * @param <E> the model item type
 * @param <CLN> the type of the node rendering the item
 */
@FunctionalInterface
public interface ICrudListViewDataControlFactory<E, CLN extends Node> {
    /**
     * Produces the node rendering the given value of a row, initially holding the item ({@code
     * null} in the "add new" row). On every edit, the node sets the new value to the given property;
     * it does not need to know which kind of row it is in.
     *
     * @param view      the list view hosting the row
     * @param itemValue the value of the row the produced node will be placed into
     * @return a node rendering the item
     */
    CLN createControl(CrudListView<E, CLN> view, ObjectProperty<E> itemValue);

}
