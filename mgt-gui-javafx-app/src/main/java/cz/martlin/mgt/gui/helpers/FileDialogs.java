package cz.martlin.mgt.gui.helpers;

import java.io.File;
import java.util.List;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Window;

/**
 * Shows file-open and file-save dialogs restricted to Markdown tasklist files.
 */
public final class FileDialogs {

    private static final String MARKDOWN_FILTER_DESCRIPTION = "Markdown files (*.md)";
    private static final String MARKDOWN_FILTER_PATTERN = "*.md";

    private FileDialogs() {
    }

    /**
     * Shows a file-open dialog restricted to Markdown files.
     *
     * @param owner the window to own the dialog
     * @return the selected file, or {@code null} if the user cancelled
     */
    public static File askForFileForRead(Window owner) {
        FileChooser chooser = createFileChooser();
        return chooser.showOpenDialog(owner);
    }

    /**
     * Shows a file-save dialog restricted to Markdown files.
     *
     * @param currentWindow the window to own the dialog
     * @return the selected file, or {@code null} if the user cancelled
     */
    public static File askForFileForWrite(Window currentWindow) {
        FileChooser chooser = createFileChooser();
        return chooser.showSaveDialog(currentWindow);
    }

    /**
     * Creates the file chooser.
     */
    private static FileChooser createFileChooser() {
        FileChooser chooser = new FileChooser();
        ExtensionFilter filter = new ExtensionFilter(MARKDOWN_FILTER_DESCRIPTION, MARKDOWN_FILTER_PATTERN);
        List<ExtensionFilter> filters = chooser.getExtensionFilters();
        filters.add(filter);
        return chooser;
    }

}
