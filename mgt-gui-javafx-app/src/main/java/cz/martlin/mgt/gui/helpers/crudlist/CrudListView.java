package cz.martlin.mgt.gui.helpers.crudlist;

import cz.martlin.mgt.gui.helpers.JavaFxUtils;
import cz.martlin.mgt.gui.helpers.dadlist.DaDListView;

import java.util.function.Supplier;

import cz.martlin.mgt.gui.helpers.dadlist.IDaDListCellControlFactory;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

/**
 * Reusable, generically-typed list view with full CRUD support, wrapping a {@link DaDListView} via
 * composition. On top of the drag-and-drop reordering {@link DaDListView} already provides, it
 * renders each item by a {@link CrudListItemBox} (the host's data control plus a remove button)
 * and appends a trailing {@link AddNewListViewItem} for creating new items.
 *
 * <p>The host renders (and edits) the items by its {@link ICrudListViewDataControlFactory data
 * control factory}. The produced controls just set the edited value of their row; an item's {@link
 * CrudListItemBox} applies it right away, via {@link CrudListViewHelpers#changeItem} (see {@link
 * #getHelpers()}), while the {@link AddNewListViewItem} adds it on its add button click.
 *
 * @param <E> the model item type
 * @param <CLN> the type of the host's data control
 */
public final class CrudListView<E, CLN extends Node> extends VBox {

    /**
     * Margin around the add and remove button (a layout constraint of this pane, hence not settable via CSS),
     * separating it from the data control.
     */
    protected static final Insets BUTTON_MARGIN = new Insets(0, 4, 0, 2);

    /**
     * The CRUD operations helper.
     */
    private final CrudListViewHelpers<E, CLN> helpers;

    /**
     * The wrapped drag-and-drop list view, holding every item but the trailing "add new" row.
     */
    private final DaDListView<E, CrudListItemBox<E, CLN>> daDListView;

    /**
     * The trailing widget appending a new item to the list when activated.
     */
    private final AddNewListViewItem<E, CLN> addNewListViewItem;


    /**
     * The host's data control factory, producing the node rendering each item.
     */
    private final ObjectProperty<ICrudListViewDataControlFactory<E, CLN>> cellDataControlFactory;


    /**
     * Builds the widget with no items and no data control factory; both are meant to be set
     * afterwards. Used by {@code FXMLLoader} when the widget is declared in FXML.
     */
    public CrudListView() {
        this(null, null, null);
    }

    /**
     * Builds the widget with no items and no data control factory. The given arguments are not used
     * (yet); set the items and the data control factory via {@link #setItems} and {@link
     * #setCellDataControlFactory} instead.
     */
    public CrudListView(Callback<ListView<E>, ListCell<E>> cellFactory, Supplier<E> newItemFactory,
                        ObservableList<E> items) {
        super();

        this.daDListView = new DaDListView<>();
        this.helpers = new CrudListViewHelpers<>(this);
        this.addNewListViewItem = new AddNewListViewItem<>(this, helpers);

        this.cellDataControlFactory = new SimpleObjectProperty<>(this, "cellDataControlFactory");

        cellDataControlFactory.addListener((obs, oldFactory, newFactory) -> {
            if (newFactory != null) {
                IDaDListCellControlFactory<E, CrudListItemBox<E, CLN>> cellControlFactory = new DadListCellControlFactoryForCrudList<>(this, newFactory);
                daDListView.setCellControlFactory(cellControlFactory);

                addNewListViewItem.setCellControlFactory(newFactory);
            } else {
                daDListView.setCellControlFactory(null);
                addNewListViewItem.setCellControlFactory(null);
            }
        });

        this.getChildren().addAll(daDListView, addNewListViewItem);

        JavaFxUtils.loadStylesheet(this);
    }

    /** Returns the property holding the items list, see {@link #setItems}. */
    public ObjectProperty<ObservableList<E>> itemsProperty() {
        return daDListView.itemsProperty();
    }

    /** Returns the items currently displayed. */
    public ObservableList<E> getItems() {
        return daDListView.getItems();
    }

    /**
     * Sets the items to display; the list is shared, not copied, and every add, remove, change and
     * reorder is applied directly to it.
     */
    public void setItems(ObservableList<E> items) {
        daDListView.setItems(items);
    }

    /** Returns the property holding the data control factory, see {@link #setCellDataControlFactory}. */
    public ObjectProperty<ICrudListViewDataControlFactory<E, CLN>> cellDataControlFactoryProperty() {
        return cellDataControlFactory;
    }

    /**
     * Sets the data control factory: the factory producing, for a given item, the node rendering
     * it. Must be set before any item gets rendered.
     */
    public void setCellDataControlFactory(ICrudListViewDataControlFactory<E, CLN> factory) {
        cellDataControlFactory.set(factory);
    }

    /** Returns the data control factory, see {@link #setCellDataControlFactory}. */
    public ICrudListViewDataControlFactory<E, CLN> getCellDataControlFactory() {
        return cellDataControlFactory.get();
    }

    /** Returns the helpers performing the CRUD operations on the items of this widget. */
    public CrudListViewHelpers<E, CLN> getHelpers() {
        return helpers;
    }


    /**
     * Cell control factory of the wrapped {@link DaDListView}: renders each item by a {@link
     * CrudListItemBox}, holding the node produced by the host's current data control factory.
     *
     * @param <E> the model item type
     * @param <CLN> the type of the host's data control
     */
    private static class DadListCellControlFactoryForCrudList<E, CLN extends Node> implements IDaDListCellControlFactory<E, CrudListItemBox<E, CLN>> {

        private final CrudListView<E, CLN> crudListView;
        private final ICrudListViewDataControlFactory<E, CLN> dataControlFactory;


        private DadListCellControlFactoryForCrudList(CrudListView<E, CLN> crudListView, ICrudListViewDataControlFactory<E, CLN> dataControlFactory) {
            this.crudListView = crudListView;
            this.dataControlFactory = dataControlFactory;
        }

        @Override
        public CrudListItemBox<E, CLN> createControl(DaDListView<E, CrudListItemBox<E, CLN>> view, E element) {
            return new CrudListItemBox<>(crudListView, element, dataControlFactory);
        }

    }

}
