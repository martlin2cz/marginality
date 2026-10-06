package cz.martlin.mgt.gui.helpers.dadlist;

import javafx.scene.layout.Region;

/**
 * Standalone visual indicator for where a dragged item will land in a {@link DaDListView}: a thin
 * box, positioned and sized by {@link DaDReorderSupport} via the inherited {@link #relocate},
 * {@link #resize} and {@link #setVisible} rather than through any method of its own. Hidden by
 * default; shown only while a drag is in progress over the owning {@link DaDListView}.
 *
 * <p>Instantiated once per {@link DaDListView} and added to its overlay pane's children exactly
 * once, for the lifetime of that widget; it is never added or removed again afterwards, only shown
 * or hidden.
 */
public final class DaDListViewDropPlaceholder extends Region {

    /** CSS style class applied to every placeholder, for default and host-overridable styling. */
    private static final String STYLE_CLASS = "dad-list-view-drop-placeholder";

    /** Initial height of the placeholder bar, in pixels, before it's resized to a cell's width. */
    private static final double DEFAULT_HEIGHT = 4.0;

    /**
     * Builds a hidden placeholder, ready to be positioned and shown by its owning
     * {@link DaDListView}.
     */
    public DaDListViewDropPlaceholder() {
        getStyleClass().add(STYLE_CLASS);
        setManaged(false);
        setMouseTransparent(true);
        setVisible(false);
        setPrefHeight(DEFAULT_HEIGHT);
    }

}
