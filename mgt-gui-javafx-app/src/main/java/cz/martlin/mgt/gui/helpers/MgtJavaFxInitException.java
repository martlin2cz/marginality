package cz.martlin.mgt.gui.helpers;

/**
 * Unchecked exception thrown when building the UI fails (e.g. loading FXML, setting a model).
 */
public class MgtJavaFxInitException extends RuntimeException {

    /**
     * Creates the exception with the given message.
     *
     * @param message the detail message
     */
    public MgtJavaFxInitException(String message) {
        super(message);
    }

    /**
     * Creates the exception with the given message and cause.
     *
     * @param message the detail message
     * @param cause the cause of the failure
     */
    public MgtJavaFxInitException(String message, Throwable cause) {
        super(message, cause);
    }
}
