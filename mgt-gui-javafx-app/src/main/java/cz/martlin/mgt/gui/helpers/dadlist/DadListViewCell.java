package cz.martlin.mgt.gui.helpers.dadlist;

import javafx.scene.Node;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

import java.util.function.BiFunction;

/**
 * The cell of a {@link DaDListView}: renders its item by the host's cell control factory (the
 * produced node becomes the cell's graphic) and, when built via {@link #create}, acts as its own
 * drag handle.
 *
 * @param <E> the model item type
 * @param <DLN> the type of the node rendering the item
 */
public class DadListViewCell<E, DLN extends Node> extends ListCell<E> {

    /** The list view this cell belongs to. */
    private final DaDListView<E, DLN> view;


    /** The host cell control factory, producing the node rendering the item. */
    private final IDaDListCellControlFactory<E, DLN> cellNodeFactory;

    /** Builds the cell, rendered by the given cell control factory. */
    public DadListViewCell(DaDListView<E, DLN> view, IDaDListCellControlFactory<E, DLN> cellControlFactory) {
        this.view = view;
        this.cellNodeFactory = cellControlFactory;
    }


    /** Renders the item by a brand-new node from the cell control factory, or nothing if empty. */
    @Override
    protected void updateItem(E item, boolean empty) {
        super.updateItem(item, empty);

        if (empty) {
            setGraphic(null);
        } else {
            Node node = cellNodeFactory.createControl(view, item);
            setGraphic(node);
        }
    }

    /**
     * Builds a cell of the given list view, rendered by its current cell control factory and
     * decorated for drag-and-drop by its reorder support.
     */
    public static <E, DLN extends Node> ListCell<E> create(DaDListView<E, DLN> view) {
        DaDReorderSupport<E> reorderSupport = view.getReorderSupport();
        IDaDListCellControlFactory<E, DLN> cellControlFactory = view.getCellControlFactory();

        DadListViewCell<E, DLN> cell = new DadListViewCell<>(view, cellControlFactory);

        reorderSupport.decorate(cell);

        return cell;
    }

}
