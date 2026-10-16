# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

This module (`cz.martlin:marginality.gui`) is the desktop GUI for **marginality**: a platform for a
notes/tasklist application that uses Markdown files and git as the storage medium. It is a JavaFX
application intended to sit on top of the engine library (`mgt-engine-java-lib`, module
`cz.martlin.mgt.engine`). This module contains only the Java GUI subproject — it does not carry the
top-level README/LICENSE (those live in the top-level directory).


## Build & test

Java 17, Maven. Maven wrapper included.

- Build: `./mvnw clean install`
- Run the app: `./mvnw javafx:run`
- Run all tests: `./mvnw test`
- Run one test class: `./mvnw -Dtest=<ClassName> test`

## Architecture

The module is JPMS-enabled (`src/main/java/module-info.java`, module name `cz.martlin.mgt.gui`). It
currently `requires javafx.controls` and exports its single package.

### Use FXML for views

New screens/views should be built with **FXML**, not assembled programmatically in Java.

- Put `.fxml` files under `src/main/resources`, mirroring the controller's package
  (e.g. `cz/martlin/mgt/gui/<feature>/<Feature>View.fxml`).
- Pair each FXML file with a controller class (`fx:controller` attribute) that holds `@FXML`-annotated
  fields/handlers; keep controllers thin and delegate logic to the engine library's services.
- Load views via `FXMLLoader` (e.g. `FXMLLoader.load(getClass().getResource(...))`), not by constructing the
  node tree in code.
- `module-info.java` must `requires javafx.fxml`, and any package containing an `fx:controller` class needs
  `opens <package> to javafx.fxml` so the loader can reflectively access it.

## Code & test style

See [`../.claude/JAVA_CODE_STYLE.md`](../.claude/JAVA_CODE_STYLE.md) for the code style (Google Java Style,
Javadoc expectations, naming conventions, member ordering, no method chaining) and test style (naming,
fixtures, round-trip testing) followed in this component.
