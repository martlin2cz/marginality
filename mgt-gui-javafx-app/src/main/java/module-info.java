module cz.martlin.mgt.gui {
    requires javafx.controls;
    requires javafx.fxml;

    requires cz.martlin.mgt.engine;

    opens cz.martlin.mgt.gui.helpers to javafx.fxml;
    opens cz.martlin.mgt.gui.helpers.dadlist to javafx.fxml;
    opens cz.martlin.mgt.gui.helpers.crudlist to javafx.fxml;
    opens cz.martlin.mgt.gui.tasksfile.tasklist to javafx.fxml;
    opens cz.martlin.mgt.gui.tasksfile.header to javafx.fxml;
    opens cz.martlin.mgt.gui.tasksfile to javafx.fxml;

    exports cz.martlin.mgt.gui.helpers;
    exports cz.martlin.mgt.gui.helpers.dadlist;
    exports cz.martlin.mgt.gui.helpers.crudlist;
    exports cz.martlin.mgt.gui.tasksfile.tasklist;
    exports cz.martlin.mgt.gui.tasksfile.header;
    exports cz.martlin.mgt.gui.tasksfile;
    exports cz.martlin.mgt.gui.main;
}
