package cz.martlin.mgt.gui.helpers.crudlist;

import javafx.scene.Node;

/**
 * A factory producing the host's data control: the node rendering (and possibly editing) a model
 * item in a {@link CrudListView}. The produced node is placed into the item's {@link
 * CrudListItemBox}, next to its remove button.
 *
 * @param <E> the model item type
 * @param <CLN> the type of the node rendering the item
 */
@FunctionalInterface
public interface ICrudListViewDataControlFactory<E, CLN extends Node> {
    /**
     * Produces the node rendering the given model item in the given list view. To apply an edit,
     * the node calls {@link CrudListViewHelpers#changeItem} with the given box.
     *
     * @param view      the list view hosting the item
     * @param item      the box the produced node will be placed into
     * @param element   the model item to render
     * @param helpers the helpers for CRUD operations on the list view
     * @return a node rendering the item
     */
    CLN createControl(CrudListView<E, CLN> view, CrudListItemBox<E, CLN> item, E element, CrudListViewHelpers<E, CLN> helpers);


}
