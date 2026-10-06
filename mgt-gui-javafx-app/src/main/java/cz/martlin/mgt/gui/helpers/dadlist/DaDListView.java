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

import java.util.function.BiFunction;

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
 * or built in code in one go, via {@link #DaDListView(BiFunction, ObservableList)}. There is no
 * dedicated reorder notification: a reorder is a plain remove+add on the items list, so whoever
 * needs to react to it listens to that list.
 *
 * <p>The host customizes how an item is rendered/edited through a <em>cell control factory</em>:
 * a function producing, for a given item, the node shown as the content of that item's cell. The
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
    private final ObjectProperty<BiFunction<ListView<E>, E, DLN>> cellControlFactoryProperty;

    /**
     * Builds the widget with no items and no cell control factory; both are meant to be set
     * afterwards, via {@link #setCellControlFactory} and {@link #setItems}. Used by {@code
     * FXMLLoader} when the widget is declared in FXML.
     */
    public DaDListView() {
        this.listView = new ListView<>();
        this.placeholder = new DaDListViewDropPlaceholder();
        this.overlayPane = createOverlayPane();
        this.reorderSupport = new DaDReorderSupport<>(listView, placeholder, overlayPane);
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
    public DaDListView(BiFunction<ListView<E>, E, DLN> cellFactory, ObservableList<E> items) {
        this();

        setCellControlFactory(cellFactory);
        setItems(items);
    }

    /**
     * Sets the cell control factory: the function producing, for the given list view and item, the
     * node shown as the content of that item's cell. Must be set before any item gets rendered.
     */
    public void setCellControlFactory(BiFunction<ListView<E>, E, DLN> cellFactory) {
        this.cellControlFactoryProperty.set(cellFactory);
    }

    /** Returns the cell control factory, see {@link #setCellControlFactory}. */
    public BiFunction<ListView<E>, E, DLN> getCellControlFactory() {
        return cellControlFactoryProperty.get();
    }

    /** Returns the property holding the cell control factory, see {@link #setCellControlFactory}. */
    public ObjectProperty<BiFunction<ListView<E>, E, DLN>> cellControlFactoryProperty() {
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
        BiFunction<ListView<E>, E, DLN> cellControlFactory = cellControlFactoryProperty.getValue();

        listView.setCellFactory(view -> DadListViewCell.create(reorderSupport, cellControlFactory));
    }


    /**
     * Returns the wrapped list view, as an escape hatch for configuration this widget doesn't
     * expose directly (e.g. {@code setFixedCellSize}, the selection model, or height bindings).
     * Do not call {@link ListView#setCellFactory} on it directly — doing so bypasses this widget's
     * drag-and-drop wiring; use {@link #setCellControlFactory} instead.
     */
    public ListView<E> getListView() {
        return listView;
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

}
