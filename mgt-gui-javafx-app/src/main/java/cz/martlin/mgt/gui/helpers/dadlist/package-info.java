/**
 * A reusable, generically-typed drag-and-drop list widget
 * ({@link DaDListView}) that wraps a plain {@link
 * javafx.scene.control.ListView} via composition rather than inheritance, adding
 * whole-cell drag-and-drop reordering of a live {@link javafx.collections.ObservableList}.
 *
 * <h2>Roles</h2>
 *
 * <ul>
 *   <li>{@link DaDListView} — the composition root: holds the wrapped
 *       {@link javafx.scene.control.ListView}, the drop-placeholder overlay, and delegates the
 *       actual drag gesture handling to {@link DaDReorderSupport}.
 *   <li>{@link DadListViewCell} — the widget's cell, rendering its item
 *       by the host's <em>cell control factory</em> (a function producing the node shown for an
 *       item).
 *   <li>{@link DaDReorderSupport} — decorates the cells with drag
 *       handlers, positions the placeholder during a drag, and mutates the list view's {@link
 *       javafx.collections.ObservableList} on drop.
 *   <li>{@link DaDListViewDropPlaceholder} — the standalone overlay
 *       node shown at the boundary where a dragged item would land.
 *   <li>{@link IDaDListCellControlFactory} — the host's cell control factory, producing the node
 *       rendering an item.
 * </ul>
 *
 * <p>The widget only ever reorders the given list in place (remove+insert), with no dedicated
 * reorder notification — whoever needs to react to it listens to the list. It does not add,
 * remove or edit items — that remains the responsibility of the nodes produced by the host's cell
 * control factory.
 */
package cz.martlin.mgt.gui.helpers.dadlist;
