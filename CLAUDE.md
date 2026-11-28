# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

`AGENTS.md` is the authoritative project guide (in Indonesian): hard rules, status, roadmap, quiz spec, and working style. Read it first. Key points are summarized here.

## Commands
```
cd src
javac *.java
java Main
```
No build tool, tests, or linter, and none may be added (no Maven/Gradle/JUnit). Verification = `javac` succeeds + manually running the Swing GUI (needs a display). All classes are in the default package under `src/`; do not add `package`. `.class` files are gitignored.

## Hard constraints (course project, code is examined by the lecturer)
- No collections (`ArrayList`, `List`, `Stack`, `Queue`, `HashMap`, ...); use plain arrays. Stack/Queue must be hand-built from arrays.
- Beginner-level Java only: no streams, generics, records, `var`, or extra libraries (JDK Swing/AWT only).
- Comments in Indonesian, short, explaining *why*.
- Do one module per request; ask before changing `Step` or the `generate()` pattern; briefly explain new code per method in Indonesian.
- `PENJELASAN.md` and `README.txt` are outdated; the code in `src/` is the source of truth.

## Architecture
Algorithms are separated from the UI like recording and replaying a video:
- Each algorithm class (`BubbleSort`, `SelectionSort`, `InsertionSort`) has `static Step[] generate(String[] input)`. It runs the algorithm once and records every step into a `Step[]`. `Step` holds the data snapshot, highlighted indices `a`/`b`, `swapped`, `sortedFrom` (sorted region on the right, Bubble), `sortedTo` (sorted region on the left, Selection/Insertion), and the explanation `text`.
- The `Step[]` is preallocated once, with a size formula specific to each algorithm. A wrong formula causes `ArrayIndexOutOfBoundsException`. Bubble uses an exact size, `n*(n-1)/2 + 2`. Selection and Insertion allocate the maximum, `n*(n-1)/2 + (n-1) + 2`, fill via `count++`, then trim to `count` with `System.arraycopy`. A new algorithm needs its own recomputed formula.
- `Helper` holds shared logic: `cekInput` (returns an error message or `null`; commas required, 2-15 items, max 8 chars each), `parseInput`, `bandingkan` (numbers numerically, numbers before text, text alphabetical case-insensitive), the explanation text builders, and per-algorithm theory text (`penjelasanAlgoritma`, index 0/1/2).
- `SortingPanel` is the GUI (input, algorithm `JComboBox`, Start/Next Step/Auto Play with speed selector, bar canvas, explanation label, theory area). It only replays `Step[]` and never contains algorithm logic. It uses lambdas and an inner class (`Canvas`), which the lecturer's rules have not confirmed, so flag them rather than assume.
- `Main` builds a `JFrame` with a `CardLayout` of two screens: `MenuPanel` (title, Start/Exit) and the app (`JTabbedPane` plus a "Menu" button). New modules are added as tabs there.

## Roadmap (see AGENTS.md for details)
Next up: Searching tab (Linear/Binary, with `low`/`mid`/`high` fields on `Step`), Stack/Queue tab, Compare mode, then a Quiz mode (5 questions per session, +10 per correct answer, answers derived from the algorithm's own `Step` output, with an explanation for every answer). Out of scope: login, database, networking, saving history.
