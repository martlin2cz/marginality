# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

This module (`cz.martlin:marginality.engine`) is the engine library for **marginality**: a platform for a
notes/tasklist application that uses Markdown files and git as the storage medium. This repo/branch contains only the
Java engine library subproject — it does not carry the top-level README/LICENSE (those live in the top-level directory).

## Build & test

Java 17, Maven. Maven wrapper included.

- Build: `./mvnw clean install`
- Run all tests: `./mvnw test`
- Run one test class: `./mvnw -Dtest=MarkdownFileManipulatorTest test`
- Run one test method: `./mvnw -Dtest=TasklistServiceTest#testSave test`

## Architecture

The module is JPMS-enabled (`src/main/java/module-info.java`, module name `cz.martlin.mgt.engine`). It exports
only `datamodel` and `service` everything else is package-private.

Data flow as for now, `File` <-> `Tasklist`:

## Line endings

The repo enforces LF via `.gitattributes` (`* text=auto eol=lf`). This matters because commonmark's
`MarkdownRenderer` always emits `\n`, and none of the I/O code (`Files.readString`/`writeString`,
`SampleFiles`) normalizes line endings — if a sample `.md` file were checked out with CRLF (e.g. from a
machine with `core.autocrlf=true` and no `.gitattributes`), exact-string-equality tests comparing generated
output against the sample file would fail on every newline.

## Code & test style

See [`../.claude/JAVA_CODE_STYLE.md`](../.claude/JAVA_CODE_STYLE.md) for the code style (Google Java Style,
Javadoc expectations, naming conventions, member ordering, no method chaining) and test style (naming,
fixtures, round-trip testing) followed in this component.