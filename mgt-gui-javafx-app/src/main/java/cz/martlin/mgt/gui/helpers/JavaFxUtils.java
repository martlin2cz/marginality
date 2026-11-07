package cz.martlin.mgt.gui.helpers;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Control;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.Optional;

/**
 * Utility class for JavaFX-related operations.
 */
public class JavaFxUtils {

    private JavaFxUtils() {
        // Private constructor to prevent instantiation
    }

    /**
     * Loads the {@code fx:root} FXML file of the given component into it; the component serves both
     * as the root and as the controller (so the FXML must not declare {@code fx:controller}). The
     * FXML file is the one named after the component's class, in the same package (e.g.
     * {@code Foo.fxml} for the class {@code Foo}).
     *
     * @param component the component to be populated and to act as the controller
     * @throws MgtJavaFxInitException if the FXML cannot be found or loaded
     */
    public static void loadFxml(Parent component) throws MgtJavaFxInitException {
        try {
            URL resource = loadResource(component, "fxml");

            FXMLLoader loader = new FXMLLoader(resource);
            loader.setRoot(component);
            loader.setController(component);

            loader.load();
        } catch (IOException e) {
            throw new MgtJavaFxInitException("Failed to load FXML", e);
        }
    }

    /**
     * Loads the CSS file of the given component and adds it to the component's stylesheets. The CSS
     * file is the one named after the component's class, in the same package (e.g. {@code Foo.css}
     * for the class {@code Foo}).
     *
     * @param component the component to load the CSS for
     * @throws MgtJavaFxInitException if the CSS cannot be found or loaded
     */
    public static void loadStylesheet(Parent component) {
        try {
            URL resource = loadResource(component, "css");

            String cssUrl = resource.toExternalForm();
            component.getStylesheets().add(cssUrl);
        } catch (IOException e) {
            throw new MgtJavaFxInitException("Failed to load CSS", e);
        }
    }

    /**
     * Shows the given contents as the scene of the given stage.
     *
     * @param stage the stage to show the scene in
     * @param contents the root node of the scene (typically a component)
     * @param initialWidth the initial width of the scene
     * @param initialHeight the initial height of the scene
     * @param title the title of the window
     */
    public static void showScene(Stage stage, Parent contents, double initialWidth, double initialHeight, String title) {
        Scene scene = new Scene(contents, initialWidth, initialHeight);

        stage.setTitle(title);
        stage.setScene(scene);
        stage.show();
    }

   /**
    * Loads the FXML file of the given application and shows it as the scene of the given stage. The
    * FXML file is the one named after the application's class, in the same package (e.g.
    * {@code App.fxml} for the class {@code App}); unlike components, it is a plain FXML (not
    * {@code fx:root}), with the application serving as its controller (so the FXML must not declare
    * {@code fx:controller}, and the package must be opened to {@code javafx.fxml}).
    *
    * @param stage the stage to show the scene in
    * @param app the application, acting as the controller
    * @param initialWidth the initial width of the scene
    * @param initialHeight the initial height of the scene
    * @param title the title of the window
    * @throws MgtJavaFxInitException if the FXML cannot be found or loaded
    */
    public static void showScene(Stage stage, Application app, double initialWidth, double initialHeight, String title) {
        try {
            URL resource = loadResource(app, "fxml");

            FXMLLoader loader = new FXMLLoader(resource);
            loader.setController(app);

            Parent contents = loader.load();
            showScene(stage, contents, initialWidth, initialHeight, title);
        } catch (IOException e) {
            throw new MgtJavaFxInitException("Failed to show scene", e);
        }
    }
                                                         

    /**
     * Finds the resource file with the given suffix that belongs to the given owner (a component or the app).
     */
    private static URL loadResource(Object owner, String fileSuffix) throws FileNotFoundException {
        Class<?> ownerClass = owner.getClass();
        String viewFxmlPath = resourceFileName(ownerClass, fileSuffix);

        URL resource = ownerClass.getResource(viewFxmlPath);
        if (resource == null) {
            throw new FileNotFoundException("Resource (" + fileSuffix + ") not found: " + viewFxmlPath + " for " + owner);
        }
        return resource;
    }

    /**
     * Returns the current window associated with the given control.
     * @param control the control from which to retrieve the current window
     * @return the current window associated with the control
     */
    public static Window currentWindow(Control control) {
        Scene scene = control.getScene();
        return scene.getWindow();
    }

    /**
     * Shows an error dialog.
     *
     * @param header the header text of the error dialog
     * @param cause the exception that caused the error
     */
    public static void showError(String header, Exception cause) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(header);
        alert.setContentText(cause.getMessage());
        alert.showAndWait();
    }

    /**
     * Shows a question dialog offering the Yes, No and Cancel answers.
     *
     * @param header the header text of the dialog
     * @param question the question to ask
     * @return {@link ButtonType#YES}, {@link ButtonType#NO}, or {@link ButtonType#CANCEL} (also when
     *     the dialog gets closed without answering)
     */
    public static ButtonType askYesNoCancel(String header, String question) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, question, ButtonType.YES, ButtonType.NO, ButtonType.CANCEL);
        alert.setTitle("Question");
        alert.setHeaderText(header);

        Optional<ButtonType> answer = alert.showAndWait();
        return answer.orElse(ButtonType.CANCEL);
    }

    /**
     * Returns the name of the resource file belonging to the given component class, relative to the
     * class's package.
     */
    private static String resourceFileName(Class<?> componentClass, String fileSuffix) {
        String className = componentClass.getSimpleName();
        return className + "." + fileSuffix;
    }

    /**
     * Ensures the model of a component can be safely set: makes sure the new one is not null and that
     * no model has been set before.
     *
     * <p>Usage:
     * <pre>
     *     public void setModel(FooModel fooModel) {
     *         this.fooModel = JavaFxUtils.checkModel(this.fooModel, fooModel, "fooModel");
     *         // ...
     *     }
     * </pre>
     *
     * @param existingModel the existing model of the component
     * @param newModel the new model to set
     * @param name the name of the model (for error messages)
     * @param <E> the type of the model
     * @return the new model
     * @throws MgtJavaFxInitException if already has a model or new model is null
     */
    public static <E> E checkModel(E existingModel, E newModel, String name) {
        try {
            if (existingModel != null) {
                throw new IllegalStateException("The " + name + " has already been set");
            }
            if (newModel == null) {
                throw new IllegalArgumentException(name + " cannot be unset");
            }

            return newModel;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new MgtJavaFxInitException("Failed to use model: " + name, e);
        }
    }

    /**
     * Ensures the model of a component can be safely used: makes sure it is not null.
     *
     * Usage:
     * <pre>
     *     public void setModel(FooModel fooModel) {
     *         JavaFxUtils.checkModel(fooModel, "fooModel");
     *         // ...
     *         processModel(fooModel);
     *     }
     * </pre>
     *
     * @param newModel the new model to set
     * @param name the name of the model (for error messages)
     * @param <E> the type of the model
     * @return the new model
     * @throws MgtJavaFxInitException if new model is null
     */
    public static <E> E checkModel(E newModel, String name) {
        try {
            if (newModel == null) {
                throw new IllegalArgumentException(name + " cannot be null");
            }

            return newModel;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new MgtJavaFxInitException("Failed to use model: " + name, e);
        }
    }
}
