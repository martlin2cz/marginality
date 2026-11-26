package cz.martlin.mgt.gui.helpers.dadlist;

import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Callback;


/**
 * Reusable, generically-typed list view with drag-and-drop reordering, wrapping a plain
 * {@link ListView} via composition rather than inheritance. Items are read from and reordered
 * directly in the given {@link ObservableList}, which also serves as the sole place every reorder
 * this widget performs is applied, so anything else holding the same list sees the change the
 * normal {@code ObservableList} way.
 *
 * <p>Can be declared in FXML (via the no-arg constructor), with its {@link #itemsProperty() items}
 * and {@link #cellControlFactoryProperty() cellControlFactory} given as attributes, e.g. {@code
 * <DaDListView items="$controller.items" cellControlFactory="$controller.cellControlFactory"/>};
 * or built in code in one go, via {@link #DaDListView(IDaDListCellControlFactory, ObservableList)}. There is no
 * dedicated reorder notification: a reorder is a plain remove+add on the items list, so whoever
 * needs to react to it listens to that list.
 *
 * <p>The host customizes how an item is rendered/edited through a <em>cell control factory</em>
 * ({@link IDaDListCellControlFactory}) producing, for a given item, the node shown as the content of that item's cell. The
 * cells themselves ({@link DadListViewCell}) are owned by this widget, which makes the whole cell
 * act as its own drag handle. It performs no other mutation (no add/remove/edit) and no
 * cross-list drag-and-drop — only reordering within the given list.
 *
 * <p>The drop position is shown by a standalone {@link DaDListViewDropPlaceholder}, added once to
 * this widget's own children (via an overlay pane stacked on top of the wrapped {@link ListView})
 * and shown, repositioned or hidden as a drag progresses.
 *
 * @param <E> the model item type
 * @param <DLN> the type of the node rendering a single item
 */
public final class DaDListView<E, DLN extends Node> extends StackPane {

    /** The wrapped list view: the base, content/interaction layer of this widget. */
    private final ListView<E> listView;

    /** Mouse-transparent pane stacked on top of {@link #listView}, holding {@link #placeholder}. */
    private final Pane overlayPane;

    /** The drop-position indicator, added once to {@link #overlayPane}'s children. */
    private final DaDListViewDropPlaceholder placeholder;

    /** The drag-gesture engine decorating {@link #listView}'s cells and reordering its items. */
    private final DaDReorderSupport<E> reorderSupport;

    /** The host cell control factory, producing the node rendering each item. */
    private final ObjectProperty<IDaDListCellControlFactory<E, DLN>> cellControlFactoryProperty;

    /**
     * Builds the widget with no items and no cell control factory; both are meant to be set
     * afterwards, via {@link #setCellControlFactory} and {@link #setItems}. Used by {@code
     * FXMLLoader} when the widget is declared in FXML.
     */
    public DaDListView() {
        this.listView = new ListView<>();
        this.placeholder = new DaDListViewDropPlaceholder();
        this.overlayPane = createOverlayPane();
        this.reorderSupport = new DaDReorderSupport<>(this, listView, placeholder, overlayPane);
        this.cellControlFactoryProperty = new SimpleObjectProperty<>(this, "cellControlFactory");

        cellControlFactoryProperty.addListener((observable, oldFactory, newFactory) -> installCellFactory());
        installCellFactory();

        getChildren().addAll(listView, overlayPane);

        JavaFxUtils.loadStylesheet(this);
    }

    /**
     * Builds the widget with the given cell control factory and items, in this order, so that the
     * items are rendered by the given factory right away.
     */
    public DaDListView(IDaDListCellControlFactory<E, DLN> cellFactory, ObservableList<E> items) {
        this();

        setCellControlFactory(cellFactory);
        setItems(items);
    }

    /** Returns the drag-gesture engine decorating the list view's cells and reordering its items. */
    protected DaDReorderSupport<E> getReorderSupport() {
        return reorderSupport;
    }

    /** Returns the wrapped list view: the base, content/interaction layer of this widget. */
    protected ListView<E> getListView() {
        return listView;
    }
    /**
     * Sets the cell control factory: the function producing, for the given list view and item, the
     * node shown as the content of that item's cell. Must be set before any item gets rendered.
     */
    public void setCellControlFactory(IDaDListCellControlFactory<E, DLN> cellFactory) {
        this.cellControlFactoryProperty.set(cellFactory);
    }

    /** Returns the cell control factory, see {@link #setCellControlFactory}. */
    public IDaDListCellControlFactory<E, DLN> getCellControlFactory() {
        return cellControlFactoryProperty.get();
    }

    /** Returns the property holding the cell control factory, see {@link #setCellControlFactory}. */
    public ObjectProperty<IDaDListCellControlFactory<E, DLN>> cellControlFactoryProperty() {
        return cellControlFactoryProperty;
    }

    /** Returns the items currently displayed and reordered. */
    public ObservableList<E> getItems() {
        return listView.getItems();
    }

    /**
     * Sets the items to display and reorder; the list is shared, not copied, and every reorder is
     * applied directly to it.
     */
    public void setItems(ObservableList<E> items) {
        listView.setItems(items);
    }

    /** Returns the property holding the items list, see {@link #setItems}. */
    public ObjectProperty<ObservableList<E>> itemsProperty() {
        return listView.itemsProperty();
    }

    /**
     * (Re)installs the {@link #listView}'s cell factory, producing drag-and-drop enabled {@link
     * DadListViewCell}s rendered by the current cell control factory.
     */
    private void installCellFactory() {
        Callback<ListView<E>, ListCell<E>> cellFactory = new ListViewCellFactory(this);
        listView.setCellFactory(cellFactory);
    }

    /**
     * Delegates to {@link #listView}, since {@link StackPane} doesn't otherwise propagate a
     * child's own (possibly bound) preferred width into this widget's reported size.
     */
    @Override
    protected double computePrefWidth(double height) {
        return listView.prefWidth(height);
    }

    /**
     * Delegates to {@link #listView}, for the same reason as {@link #computePrefWidth(double)}.
     */
    @Override
    protected double computePrefHeight(double width) {
        return listView.prefHeight(width);
    }

    /** Builds a plain, empty cell. */
    private ListCell<E> createDefaultCell() {
        return new ListCell<>();
    }

    /** Builds the mouse-transparent overlay pane holding {@link #placeholder}. */
    private Pane createOverlayPane() {
        Pane pane = new Pane();
        pane.setMouseTransparent(true);
        pane.getChildren().add(placeholder);
        return pane;
    }

    /**
     * Moves an item within the list view's items (a plain remove+add, observable by anyone
     * listening to that list). A no-op if the item would end up back where it started.
     *
     * @param fromIndex the current index of the item to move
     * @param insertIndex the index to insert the item at, after it has been removed from {@code
     *     fromIndex}
     */
    public void moveItem(int fromIndex, int insertIndex) {
        if (fromIndex == insertIndex) {
            return;
        }

        ObservableList<E> items = listView.getItems();
        E moved = items.remove(fromIndex);
        items.add(insertIndex, moved);
    }

    /** Cell factory producing drag-and-drop enabled {@link DadListViewCell}s rendered by the host's cell control factory. */
    private class ListViewCellFactory<E, DLN extends Node> implements Callback<ListView<E>, ListCell<E>> {
        private final DaDListView<E, DLN> view;

        private ListViewCellFactory(DaDListView<E, DLN> view) {
            this.view = view;
        }

        @Override
        public ListCell<E> call(ListView<E> param) {
            return DadListViewCell.create(view);
        }
    }
}
