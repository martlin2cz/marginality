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
currently `requires javafx.controls` and exports some packages.

### Components

The UI is built from components that are their own controllers (`fx:root` FXML loaded via
`JavaFxUtils.loadFxml(this)`), coordinated by their parents through `Consumer` callbacks. See
[`../.claude/JAVAFX_CODE_STYLE.md`](../.claude/JAVAFX_CODE_STYLE.md) for how to create them, the data flow,
naming, and the helpers.

## Code & test style

See [`../.claude/JAVA_CODE_STYLE.md`](../.claude/JAVA_CODE_STYLE.md) for the code style (Google Java Style,
Javadoc expectations, naming conventions, member ordering, no method chaining) and test style (naming,
fixtures, round-trip testing) followed in this component, and
[`../.claude/JAVAFX_CODE_STYLE.md`](../.claude/JAVAFX_CODE_STYLE.md) for the JavaFX-specific rules and
exceptions.
