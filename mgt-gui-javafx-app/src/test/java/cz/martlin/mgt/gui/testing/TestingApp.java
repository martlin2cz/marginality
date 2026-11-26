package cz.martlin.mgt.gui.testing;

import cz.martlin.mgt.gui.crudlist.CrudListViewDemoApp;
import cz.martlin.mgt.gui.helpers.dadlist.DaDListViewDemoApp;

/**
 * Entry point for manually exercising and visually testing {@link DaDListViewDemoApp}. Lives under
 * {@code src/test}, so it is not part of the real application's module and must be run via
 * {@code mvnw test-compile exec:java@testing-app} rather than directly from the
 * {@code cz.martlin.mgt.gui} module.
 */
public class TestingApp {

    /**
     * Launches the demo.
     * Insert call to particular demo app here.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        // DaDListViewDemoApp.main(args);
        CrudListViewDemoApp.main(args);
    }
}
