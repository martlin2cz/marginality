package cz.martlin.mgt.gui.helpers.dadlist;

import javafx.scene.Node;

/**
 * A factory producing the node rendering a model item in a {@link DaDListView}. The produced node
 * becomes the cell's graphic; the whole cell (including that node) acts as the drag handle.
 *
 * @param <E> the model item type
 * @param <DNL> the type of the node rendering the item
 */
@FunctionalInterface
public interface IDaDListCellControlFactory<E, DNL extends Node> {

    /**
     * Produces the node rendering the given model item in the given list view. Called anew each
     * time a cell renders an item.
     *
     * @param view    the list view hosting the item
     * @param element the model item to render
     * @return a node rendering the item, to be set as the cell's graphic
     */
    DNL createControl(DaDListView<E, DNL> view, E element);

}
