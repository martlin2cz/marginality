# JavaFX code style

Conventions for the JavaFX GUI code in this repository. Builds on [`JAVA_CODE_STYLE.md`](JAVA_CODE_STYLE.md);
everything there applies unless stated otherwise below.

## Components

- Every piece of UI is a component: a class extending a JavaFX node (usually a layout pane, e.g.
  `BorderPane`, `VBox`). There are no separate controller classes; the component is its own controller.
- If the component's structure is mostly fixed, describe it in FXML. If it is mostly dynamic (built
  from data, varying number of children, ...), build it manually in Java. Mixing is fine: a fixed FXML
  skeleton whose parts get filled in Java.
- Long-running work (file IO, git, ...) must not block the FX application thread once it gets slow; use a
  `javafx.concurrent.Task`.

### Components with FXML

- The FXML file is named after the class and lives in the same package under `src/main/resources`
  (`cz/martlin/mgt/gui/foo/FooPane.java` ↔ `cz/martlin/mgt/gui/foo/FooPane.fxml`).
- The FXML root is `<fx:root type="...FooPane">`, **without** `fx:controller`.
- The no-arg constructor calls `JavaFxUtils.loadFxml(this)`, which finds the FXML file and uses the
  component as both the root and the controller (and `JavaFxUtils.loadStylesheet(this)` for a
  same-named `.css` file, if the component has one).
- Injected children are `private` fields annotated with `@FXML`; model-independent wiring (cell
  factories, handlers, ...) goes into a `private` `@FXML void initialize()`. FXML event handlers are
  `private` `@FXML` methods.
- Don't reference the model from FXML (`$controller.foo.bar`, `${...}`); it is not set yet at load time.
- The package must be `opens ... to javafx.fxml` in `module-info.java`.
- Keep styling out of FXML `style` attributes; prefer a stylesheet with style classes.

### Component model

- A component is usually an editor of exactly one model object (e.g. `MgtTasklistView` of a `Tasklist`).
- The model field starts as `null`; the component has a no-arg constructor (so it can also be declared
  in a parent's FXML).
- The owner sets the model once via `setFoo(Foo)` (with an optional `getFoo()` next to it), at some point
  after creating the component. The setter stores it and binds/wires the controls to it in a private `bindToFoo(Foo)`.
- Setting the model a second time (or to `null`) is an error: throw an `IllegalStateException`
  (resp. `NullPointerException`). To show another model object, create a new component.

## Data flow

- The parent component is the coordinator and the single source of truth for shared state. Children
  hold no copy of it.
- Children notify the parent via callbacks; the parent pushes state down by calling the children's
  methods. Don't use (bidirectional) bindings to share state between components.
- Prefer `Consumer<T>` (or another `java.util.function` interface) as a callback over custom JavaFX
  events. Register it in the parent's `initialize()`, e.g. `fooView.setOnBarChanged(this::applyBarChange)`.
- Callback fields default to a no-op (`bar -> { }`), so the component works without a handler.
- An action that may fail (e.g. opening a file) changes the state only when it succeeds.

## Naming

- Components are named by what they show plus the node kind: `TasklistPane`, `MgtTasksFileHeaderPane`.
- `fx:id`s and their `@FXML` fields are named by role plus kind: `pathLabel`, `nameField`, `headerView`.
- FXML event handlers: `onXxx` after the user action (`onOpen`).
- Callbacks: field `onXxx`, setter `setOnXxx(Consumer<T>)`, named after what happened (`onFileSelected`).
- Methods that switch what a component displays: `setToXxx` (`setToFile`, `setToTasklist`,
  `setToEmptyState`).

## Properties

- When a component exposes an observable value, use the JavaFX property convention, in this order:
  `fooProperty()`, `getFoo()`, `setFoo(Foo)`. The backing field is named `foo`.
- For a value only the component may change, use a `ReadOnlyObjectWrapper` (or similar), expose
  `ReadOnlyObjectProperty` from `fooProperty()` and omit `setFoo`.
- Use a property only when something is expected to observe it; otherwise a plain private field is enough.

## Code style

Same as the Java code style, with these exceptions:

- Javadoc is allowed (not required) on every field and method, including private ones. Exception:
  overridden and implemented methods are not documented.
- Unless a method is intended to be called from outside the component (its public API), its Javadoc is
  one sentence only, without `@param`, `@return` and `@throws`. Only the public API methods use the full
  format.
- Member order: constants, fields, `@FXML` fields, constructors, the private
  `@FXML` `initialize()`, public API methods, event handlers, then helper and other private methods.

## Helpers (`cz.martlin.mgt.gui.helpers`)

- `JavaFxUtils`: provides generic helpers and utilities fro the JavaFx (FXML loading, dialog showing, ...)
- `FileDialogs`: file choosers for specific purposes
- `MgtJavaFxInitException`: unchecked exception for failures while building the UI (e.g. FXML loading).
- New generic, non-feature-specific JavaFX helpers belong here; feature logic does not.
