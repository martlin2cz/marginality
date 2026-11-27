---
name: update-docs
description: Bring the marginality project documentation (all README files, sample-data/, screenshots/) up to date with the actual behaviour of the code, and verify every documented command by running it.
argument-hint: "[optional: subproject or directory to limit the update to]"
disable-model-invocation: true
---

# Update the project documentation

Your job is to make the documentation of the _marginality_ project match the **current, actual
behaviour** of the code. Documentation means:

1. **All README files** in the repository (any case: `README.md`, `README.MD`, ...).
2. The **`sample-data/`** directory (sample files + its README).
3. The **`screenshots/`** directory (images + its README).

If `$ARGUMENTS` is non-empty, limit the work to that subproject/directory; otherwise cover the whole
repository.

All paths below are relative to the repository root (the directory containing `.git`, `LICENSE` and
the top-level `README.md`). Determine it with `git rev-parse --show-toplevel` first and work from there.

## 1. Inventory

- Find every README (this also catches new, not-yet-committed ones and skips deleted ones):
  `find . \( -name .git -o -name target -o -name worktrees -o -name node_modules \) -prune -o -iname 'readme*' -type f -print`.
- List the contents of `sample-data/` and `screenshots/`.
- Learn what changed since the docs were last touched: for each doc file run
  `git log -1 --format='%h %ad' -- <file>`, then `git log --oneline <that-commit>..HEAD -- <subproject>`
  and skim the relevant diffs. Also check `git status` for uncommitted work (renames, new dirs, ...).
- Read each subproject's `CLAUDE.md` and `pom.xml` — they describe the build, modules and how to run
  things, and are the quickest source of truth for what the README should say.

## 2. Check each README against reality

For every README, verify each statement against the code, not against other docs:

- Module/artifact names, Java version, dependencies, entry points, features described.
- Directory names and links (e.g. relative links to other files/dirs must resolve — check them).
- Missing information that a newcomer would need and that has since become true (e.g. a new
  subproject, a new way to run the app, a new supported file format). Keep additions short and in the
  existing tone; do not turn a 3-line README into an essay.
- The top-level `README.md` should still correctly describe the overall project and list/point to the
  subprojects, `sample-data/` and `screenshots/` if it references them.

### Verify every documented command

Every shell command that appears in a README (code blocks and inline `code` that is clearly a command)
**must be actually executed** to prove it works:

- Run it from the directory the README implies (usually the README's own directory). Use the Bash
  tool (Git Bash) so `./mvnw` works as documented.
- Respect inter-module dependencies: the GUI app depends on the engine library, so run
  `./mvnw clean install` in `mgt-engine-java-lib/` before verifying GUI commands.
- Long-running / interactive commands (e.g. `./mvnw javafx:run`, which opens a window and blocks):
  run them in the background, wait until the app is up (for the GUI: a `java` process whose
  `MainWindowTitle` is `Marginality`) or the log shows a failure, then stop the process. A clean start
  with no exception counts as success. Stopping the app yourself makes Maven log
  `ExecuteException: Process exited with an error: -1` and `BUILD FAILURE` / exit code 1 — that is
  expected and is **not** a failure of the command; only exceptions logged *before* you stopped it count.
- If a command fails, find out whether the **docs** are wrong (outdated goal, path, flag, name) or the
  **code** is broken. Fix the docs in the first case; in the second case do not "fix" the docs to hide
  it and report it to the user.
- Do not run commands that are destructive or outward-facing (push, deploy, publish, deleting user
  data); list them in the report as "not executed" with the reason.

## 3. sample-data/

- Read each sample file and check it is still in the format the engine actually reads and writes.
  The source of truth is the engine code and its test resources (look at the sample/fixture `.md`
  files under `mgt-engine-java-lib/src/test/resources/` and the parsing/rendering code).
- Where practical, prove it: load the sample through the engine (e.g. a throw-away test or snippet in
  the scratchpad directory, never committed) and check it parses ideally round-trips to identical
  output.
- If the format has evolved, update the sample files so they demonstrate the current format, and add
  samples for newly supported features if there are none. Keep LF line endings (the repo enforces it).
- Make sure `sample-data/README.MD` describes what is actually in the directory (list the files and
  what each demonstrates if there is more than one).

## 4. screenshots/

- Open every image with the Read tool and compare it with the current UI (FXML files, components,
  labels, buttons in `mgt-gui-javafx-app/src/main/`). Note anything visibly outdated: missing/renamed
  buttons, changed layout, old titles.
- If a screenshot is outdated, try to regenerate it: start the app (`./mvnw javafx:run`, ideally with
  a file from `sample-data/` loaded, e.g. `./mvnw javafx:run -Djavafx.args="../sample-data/hello.md"`),
  capture the application window, save it over the old file with the same name, then stop the app.
  Look at the new image before keeping it.
- Capture the window with the Win32 `PrintWindow(hwnd, hdc, 2)` call (PowerShell `Add-Type` with
  `user32.dll` `GetWindowRect` + `PrintWindow`, after `SetProcessDPIAware`), drawing into a
  `System.Drawing.Bitmap` of the window size. Do **not** use `CopyFromScreen`: it copies whatever is
  on top of the screen region, so another window (the user's browser, ...) ends up in the image. Save
  captures to the scratchpad first; if a capture shows anything other than the app, delete it
  immediately and do not use it.
- `PrintWindow` may add a black border around the window. If the existing screenshot already shows
  the same UI, keep the existing file rather than replacing it with a worse capture.
- If you cannot produce a faithful screenshot, **do not fake or edit one** and leave the old file and
  tell the user exactly which screenshot is outdated and why.
- Make sure `screenshots/README.MD` lists/describes the screenshots actually present, and that any
  README referencing a screenshot points to an existing file.

## 5. Finish

- Fix obvious typos in the touched docs while you are at it, but do not reformat unrelated content.
- Do not commit; leave the changes in the working tree for the user to review.
- Report to the user, concisely:
  - each doc file changed and why (one line each),
  - each command executed and its result (passed / failed + short reason / not executed + why),
  - anything outdated you could not fix yourself (broken code, screenshots you could not retake).

