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

    /** The host cell control factory, producing the node rendering the item. */
    private final BiFunction<ListView<E>, E, DLN> cellNodeFactory;

    /** Builds the cell, rendered by the given cell control factory. */
    public DadListViewCell(BiFunction<ListView<E>, E, DLN> cellControlFactory) {
        this.cellNodeFactory = cellControlFactory;
    }


    /** Renders the item by a brand-new node from the cell control factory, or nothing if empty. */
    @Override
    protected void updateItem(E item, boolean empty) {
        super.updateItem(item, empty);

        if (item == null || empty) {
            setGraphic(null);
        } else {
            Node node = cellNodeFactory.apply(getListView(), item);
            setGraphic(node);
        }
    }

    /** Builds the cell, rendered by the given cell control factory and decorated for drag-and-drop. */
    public static <E, DLN extends Node> ListCell<E> create(DaDReorderSupport<E> reorderSupport, BiFunction<ListView<E>, E, DLN> cellControlFactory) {
        DadListViewCell<E, DLN> cell = new DadListViewCell<>(cellControlFactory);

        reorderSupport.decorate(cell);

        return cell;
    }

}
