# Project Audit

## Original state
- Original HEAD: `4e072d6949805a53caba748a9a6b9e6deb65e318`.
- Default branch main, clean clone, local branch codex/productionize. No pushes/history changes.
- Latest README commit 2025-02-15; last source upload `fc627bf`, 2024-09-11.
- Inspected 2026-10-08 before implementation changes. 17 Java sources and 25 tracked .class files. Existing .gitignore already ignores *.class; tracked binaries remain tracked despite this rule.

## Entry point
`counter.JFrameTest.main` opens GUI.CounterGUI. README incorrectly names WeekAlarmClock, which has no main method. JFrameTest is a launch harness, not an automated test.

## Architecture
Interfaces separate time, chained settable circular counters, weekly clock, alarm manager and Swing GUI. Seconds carry into minutes, hours, days. AlarmManager HashMap keys alarms by formatted time and dispatches active alarms; GUI also checks triggering for display.

## Source layout
`WeeklyAlarmClock/WeeklyAlarmClock/{alarm,clock,counter,time,GUI}`; preserve package capitalization. Sources and compiled classes interleaved. No archives/datasets or IDE metadata found.

## Dependencies
Java SE for application. Existing WeekAlarmClockTest imports JUnit Jupiter plus legacy junit.framework.Assert. No dependency/build manifest; standalone JUnit Platform 1.11.4 supplied both for investigation outside repository.

## Data files
None required. Time/alarms kept in memory. No absolute filesystem paths found in Java sources.

## Build process
No Maven/Gradle. Application sources (excluding WeekAlarmClockTest) compiled unchanged with Temurin 11.0.32.1, `javac --release 8 -encoding UTF-8 -Xlint:all`, two missing serialVersionUID warnings. Existing test compiled with standalone JUnit on classpath, with deprecation notice.

## Tests
WeekAlarmClockTest is a genuine JUnit 5 test: two active @Test methods (Alarm, Klocka), Tid annotation commented out. Standalone runner executed both: 2 passed, 0 failed. This is an investigation, not a reproducible repository build.
The long-tick expectation encodes the existing 60-hour day bug. Passing tests do not establish correct weekly time semantics. Alarm test also relies on HashMap iteration order/string formatting.

## Runtime requirements
Java 8 language/API compatibility confirmed with --release 8. Startup on Java 11 produced one visible GUI window without an uncaught exception; closed by harness. Full interactive alarm behavior not verified. Recommend Java 11 for a later shared build baseline.

## Problems discovered
- CircularCounter24 calls super(60, ...) instead of 24. Existing tick test passes with this behavior.
- CounterGUI timers use 1 millisecond, not 1000; clock does not advance at wall-clock seconds.
- CounterGUI ignores its supplied WeekAlarmClock and constructs another.
- Time setters use modulo without rejecting negative inputs; SettableCounter accepts unbounded values.
- CircularCounter.toString dereferences nullable nextCounter.
- 25 tracked binaries may not correspond to source and are not inputs to investigation builds.
- Existing .gitignore already has class/archive rules; cannot untrack old binaries by ignoring alone.

## Cleanup opportunities
After approval, untrack compiled artifacts while preserving all source, add target/bin/out IDE exclusions, retain package paths and split test compilation. Do not delete binary history. No domain behavior changes in this phase.

## Docker feasibility
Domain compilation/tests are headless. Swing needs a graphical display. Later implement build/test/package Docker, native GUI primary; optional X11 only when useful. No Dockerfile in this phase.

## Recommended modernization
After approval: minimal Maven build with separate JUnit test source, replace legacy unused import, characterize rollover/alarms/counter pause-resume/Time parsing, then explicitly fix 24-hour rollover and timer with reviewed expected behavior. Test alarm insertion/removal/trigger semantics without GUI; avoid brittle HashMap order assertions. Reuse only GPS infrastructure pattern.

## Approved phase 2: expected semantics before fixes (2026-10-08)

Evidence: original README, package/interface design, Time's 24-hour formatting/parsing and modulo setters, counter names and chaining, WeekAlarmClock.tickTack, and the user's explicit quotation that the course report requires continuous running with GUI updates once per second. No separate course report file is present in this repository; its wording is supplied by the user, not independently verified from a document.

Expected supported behavior:
- Day indices 0..6 correspond to Mon..Sun. Hours 0..23, minutes/seconds 0..59.
- One tickTack call advances exactly one simulated second, independent of wall-clock time. Carry: 59 seconds -> next minute; 59 minutes -> next hour; 23:59:59 -> following day 00:00:00; Sun -> Mon on weekly wrap.
- Valid explicit time can be set and read back. Time is a value object; custom composed counters remain responsible for ticking.
- Positive Time setter overflow continues to use existing modulo semantics. String parser already rejects malformed/out-of-range time strings. SettableCounter has no invalid-value validation; do not invent a new exception contract in this pass. Negative numeric inputs remain a documented limitation.
- Counters increase/decrease circularly within their configured range for valid state; carry invokes the next counter; pause/resume and reset keep their existing meanings.
- Alarms are keyed by full formatted weekday/time, replace an existing alarm at the same key, and are returned in unspecified order. Remove-one operates by time key; remove-all clears the map.
- An active alarm is dispatched after the clock advances to its exact matching time. No dispatch at nonmatching times or when inactive. Firing neither stops the clock nor removes/deactivates the alarm, so weekly recurrence remains possible. setTime alone does not dispatch alarms.
- GUI uses a nominal 1000 ms Swing Timer for one-second advancement. Analog refresh should also be nominally once per second. Event-dispatch-thread delays may cause drift; this is an educational simulated clock, not a wall-clock synchronization service.
- Existing long-run test intent is preserved: 1,500,000 seconds from Mon 00:00:00 means Thu 08:40:00 (17 days plus 8:40, weekday index 3), not Sun. Restore the commented-out explicit-time test and retain alarm add/remove/active-state intent with order-independent assertions.

Regression sequence: add Maven/test configuration and failing tests first, run on unchanged application Java sources, record failures, then apply the smallest corrections. GUI timing is checked separately by a native startup/timing probe; it is not a headless pixel test. No java.time replacement or Fitness changes.

### Reproduction before application fixes
Maven ran 36 regression cases against the original application sources: 8 failed, 28 passed, 0 errors/skips. Failures: 24-hour counter carry, decreasing hour initial bound, next-day carry, Sunday/Monday carry, full-week return, original 1,500,000-second workload, midnight alarm dispatch, and weekly alarm recurrence. The recurrence failure (3 callbacks instead of 2) reveals how Time's modulo-24 display masks an internal 60-hour counter and repeats displayed hours within one internal day.

The native GuiTimingProbe independently checks elapsed time versus simulated seconds, matching alarm indication and continued ticking. Its pre-fix result and exact elapsed/tick counts are preserved in audit-evidence/gui-timing-before.txt. It intentionally runs separately from headless tests, and does not change application code to expose internals. Before this run, only build metadata and tests were changed; application files remained unchanged.

### Minimal planned fixes
- CircularCounter24: change super(60, ...) to super(24, ...), preserving composed counter implementation and interfaces.
- CounterGUI: change both Swing Timer delays from 1 to 1000 ms, preserving existing event handlers and layout.
- No unrelated input-validation or GUI architecture changes. Existing supplied-clock constructor issue, set-time extra tick and timer lifecycle limitations remain documented for a later scope.
- Build with the verified JDK 11 baseline, compile application/tests with --release 8. Retain Java 8 syntax/API compatibility; use Java 11 for validated native/container execution.

### Completed validation and cleanup
- JDK 11/Maven 3.9.9: mvn -B test and mvn -B package both succeeded; 36 cases, 0 failures/errors/skips.
- Headless suite breakdown: clock 15, counters 8, Time 9, alarm management 4.
- GUI before: 144 simulated seconds in 2.3149863 real seconds. After: 2 simulated seconds in 2.3365511 real seconds, visible alarm indication and continued ticking. Standalone probe in tools/GuiTimingProbe.java; GUI interactions/pixels not exhaustively covered.
- java -jar target/weekly-alarm-clock.jar opened the Klocka window. Closing it hides the window but leaves original Swing timers running; validation stopped only its own process. Documented Ctrl+C termination and retained original lifecycle.
- javap verified class major version 52 (Java 8 bytecode). Build/runtime tested on Java 11; no modern syntax introduced.
- docker build -t weekly-alarm-clock . passed, including clean verification and 36 tests on Linux.
- docker run --rm --network none weekly-alarm-clock passed, 36 tests offline.
- Docker artifacts target exported JAR and reports successfully.
- Removed exactly 25 tracked .class files using git rm; complete inventory preserved in audit-evidence/tracked-binaries-before.txt and original history. No application Java files deleted. Original test moved to the Maven test source tree with its package and meaningful intent retained.
- Only three application lines changed: one counter bound and two Timer delays. New Maven, tests, Docker, ignores, docs and optional native probe accompany those changes.
- Existing CRLF source endings are retained to avoid whole-file source churn; diff whitespace validation treats CR as line ending.
- No push or Fitness changes. Original audit sections above describe the baseline; this approved-phase section records the current state.
