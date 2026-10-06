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
 *       producing the data control rendering (and editing) an item.
 *   <li>{@link CrudListViewHelpers} — the add/remove/change
 *       operations the list view offers to its parts and to the host's data controls.
 * </ul>
 *
 * <p>Editing an item's content is up to the host's data controls, which apply their edits via
 * {@link CrudListViewHelpers#changeItem}. A newly-created item is
 * rendered and edited by the very same data control factory, exactly like any other item — there
 * is no separate "new item" editing mechanism.
 */
package cz.martlin.mgt.gui.helpers.crudlist;

