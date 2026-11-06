/**
 * CRUD-enabled list widget ({@link CrudListView}), layering per-item
 * removal and a trailing "add new item" affordance on top of {@link
 * cz.martlin.mgt.gui.helpers.dadlist.DaDListView}'s drag-and-drop reordering, again via composition.
 *
 * <h2>Roles</h2>
 *
 * <ul>
 *   <li>{@link CrudListView} — the composition root: wraps a {@link
 *       cz.martlin.mgt.gui.helpers.dadlist.DaDListView} and appends an {@link
 *       AddNewListViewItem} below it.
 *   <li>{@link CrudListItemBox} — the node rendering a single item:
 *       the host's data control plus a remove button at its right end.
 *   <li>{@link AddNewListViewItem} — the standalone trailing widget
 *       that appends a new item to the list when activated.
 *   <li>{@link ICrudListViewDataControlFactory} — the host's factory
 *       producing the data control rendering (and editing) an item, in either kind of row.
 *   <li>{@link CrudListViewHelpers} — the add/remove/change
 *       operations the list view offers to its parts.
 * </ul>
 *
 * <p>Editing is up to the host's data controls, which just set the value of their row on every
 * change. What happens with it depends on the row: an item's box applies it to the list right away
 * (via {@link CrudListViewHelpers#changeItem}), the "add new" row keeps it until its add button
 * gets clicked, then appends it to the list and resets.
 */
package cz.martlin.mgt.gui.helpers.crudlist;
