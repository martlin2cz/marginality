# Java code & test style

Conventions for java files in this repository. Not enforced by an automated checkstyle config yet
(no `checkstyle.xml`/plugin is wired into `pom.xml`).

## Code style

- Base style: [Google Java Style](https://google.github.io/styleguide/javaguide.html).
- Follow the 5-50-500 rule (usually no more than 5 classes in a package, no more than 50 lines of code per method and  
  no more than 500 lines of class code (without comments)).
- Every class has a Javadoc header, and at least every public method has a Javadoc comment. It doesn't need to
  be complete — usually one sentence describing the purpose of the class/method and its parameters/return
  value is enough.
- Prefer `final` fields and `static` methods wherever possible. The codebase favors a functional style with
  minimal mutable state.
- Member order within a class: constants, fields, constructors, public API methods, other public methods
  (e.g. overloads of the public API), private/protected implementing methods (including abstract method
  declarations/implementations/overrides), helper methods, then `hashCode`, `equals`, `toString`.
- One method call per line — don't chain calls; store intermediate results in local variables. This keeps
  debugging easy and makes it simple to add logging or breakpoints on any step.

## Test style

- For a class `Foo`, test class is usually called `FooTest`, only where multiple test classes exist for the same class
  distinguish them, like `FooPublicApiTest` and `FooHelpersTest`.
- Test methods are named with a `test` prefix (`testLoad`, `testSaveLoadSave`, ...), describing the
  operation(s) under test. Do not use underscore ("_") even in the long names, like 
 `testSaveAndLoadWhenInputContainsFooAndBarIsNotSet`.
- Use real fixtures over mocks: `SampleData`/`SampleFiles` (see below) and JUnit's helpers, rather than mocking.
- Name comparison locals `expectedX`/`actualX` explicitly and assert with `assertEquals(expected, actual)`
  (expected first) — makes failures read naturally and matches JUnit's own convention.
- Cover a round-trip, not just one direction, whenever a feature has an inverse (parse/generate, load/save):
  read-write-read and write-read-write, asserting the intermediate and final values are equal. This catches
  asymmetries a single-direction test would miss.
- Where applicable (5+ cases of the similar code), extract private helper method.

### Testing fixtures (`cz.martlin.mgt.engine.testing`, test-scope only)

- `SampleData` contains canonical instances matching sample files, e.g. `SampleData.hello()`
  matches `src/test/resources/samples/hello.md`.
- `SampleFiles` loads a sample file's text from the classpath (note the leading `/samples/` — the class
  lives in a subpackage, so an unqualified resource path would resolve relative to it instead) and provides
  helpers like `makeTemporary(name)` for tests that need a real `File`.
- `src/test/resources/samples` holds the sample Markdown files, named after the `Tasklist` they represent
  (`hello.md` <-> `SampleData.hello()`).
