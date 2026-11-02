module cz.martlin.mgt.gui {
    requires javafx.controls;
    requires javafx.fxml;

    requires cz.martlin.mgt.engine;

    opens cz.martlin.mgt.gui.tasklist to javafx.fxml;

    exports cz.martlin.mgt.gui.helpers;
    exports cz.martlin.mgt.gui.tasklist;
    exports cz.martlin.mgt.gui.main;
}
