# Weekly Alarm Clock

## What it does

A recovered Java Swing university project with a simulated weekly clock, digital and analog displays, time setting, alarm listing, adding/removing alarms, and a GUI indication when an alarm matches. It demonstrates custom counters, interfaces and composition. It is a course application, not production scheduling software.

## Original course context

The original implementation and Git history are preserved. Recovery started at `4e072d6949805a53caba748a9a6b9e6deb65e318`. The original README specifies continuous running with one-second updates; the owner also supplied that requirement from the course report. No separate report document is included in this repository.

Restoration adds a reproducible build and regression tests, removes generated binaries, and corrects three application lines: a 24-hour counter bound and two GUI timer intervals. No rewrite, java.time substitution, package renaming, or new framework was introduced. See [PROJECT_AUDIT.md](PROJECT_AUDIT.md) for original findings and before/after evidence.

## Architecture

The clock is composed of second, minute, hour and day counters. A counter crossing its limit tells the next counter to count, so time progresses through object composition rather than one monolithic calculation.

- CounterType and SettableCounterType define counting and setting contracts.
- CircularCounter supplies shared rollover, direction and pause/resume behavior; specialized counters choose the limits.
- TimeType/Time describe the displayed time and parsing/formatting.
- AlarmClockType/WeekAlarmClock combine counters and an AlarmManager.
- AlarmType/Alarm describe an alarm and its active state.
- CounterGUI renders and controls the domain objects through Swing listeners. Domain tests do not need a display.

## Packages

Package | Responsibility
--- | ---
`counter` | CircularCounter, CircularCounter24, Circularcounter60, Counter7, SettableCounter and interfaces; JFrameTest is the application launcher
`time` | TimeType and Time values, parsing and formatting
`alarm` | AlarmType, Alarm and time-keyed AlarmManager
`clock` | AlarmClockType and composed WeekAlarmClock
`GUI` | CounterGUI with digital and analog views and controls

Application source remains in `WeeklyAlarmClock/WeeklyAlarmClock/`. Maven adapts to this layout. The original clock/WeekAlarmClockTest.java was moved to `src/test/java/clock/` without changing its package; useful old assertions were preserved, the disabled time-setting test restored and order-dependent assertions replaced. Additional domain tests use the same package names.

## Clock model

- Monday is day 0; Sunday is day 6.
- Valid clock state: day 0..6, hour 0..23, minute/second 0..59.
- Each `tickTack()` advances one simulated second, then checks alarms.
- Seconds carry at 60, minutes at 60, hours at 24, days at 7.
- Sunday 23:59:59 advances to Monday 00:00:00.
- Setting a valid Time updates the counters without dispatching an alarm immediately.
- The GUI advances using a nominal 1000 ms Swing Timer; the analog refresh timer also uses 1000 ms. Neither is a precision wall-clock source. Delays on Swing's event thread can cause drift.

Previously, CircularCounter24 incorrectly used 60. Time formatted the internal hours modulo 24, hiding some of the problem and allowing repeated displayed hours in a single internal day. Regression tests now cover day/week transitions and alarms across midnight.

## Alarm model

AlarmManager uses a HashMap keyed by formatted weekday/time. Adding another alarm at the same time replaces the previous alarm. Listing order is unspecified. Removal uses the same time key; remove-all clears the map.

An active alarm fires on an exact match after a tick. It does not fire on other times or while inactive. Firing does not stop the clock or deactivate/remove the alarm, allowing weekly recurrence. The standard Alarm prints `VAKNA!`; CounterGUI also updates its alarm-indication text field.

Alarms are in memory only. This application does not persist alarms or schedule operating-system notifications.

## Build

Verified environment: JDK 11 (Temurin 11.0.32.1 locally) and Maven 3.9.9. Set JAVA_HOME and PATH to a JDK, not a JRE. Maven uses UTF-8 and `--release 8` to preserve the original Java 8 language/API compatibility; generated class major version 52 was checked. Java 11 is the supported, verified build/run baseline for this recovery. Application runtime dependencies are Java SE only; JUnit 5 is test-only.

From repository root:

```sh
mvn -B test
mvn -B package
```

Packaging runs tests and creates `target/weekly-alarm-clock.jar`. Plugins/JUnit versions are pinned. Maven needs network access to fetch dependencies initially. No IDE or historical .class file is required.

On the recovery workstation, the parent helper can select the portable tools for the current PowerShell session:

```powershell
. ..\Enable-RecoveryTools.ps1
```

The helper is workspace-local, not needed in another clone with the prerequisites installed.

## Tests

**36 headless test cases passed** on Windows and Linux Docker:

- WeekAlarmClockTest (15): original explicit-time/alarm/long-run intent; single-second and boundary ticks; full week; independent time snapshots; matching/inactive alarms; continued ticking; weekly recurrence.
- CounterTest (8): 24/60/7 bounds and carry, decreasing counters, set/reset, pause/resume, existing disabled behavior for an unsupported counter size.
- TimeTest (9): weekday/plain-time parsing, formatting, existing positive modulo behavior and malformed-string rejection.
- AlarmManagerTest (4): listing, removal, replacement at the same key, exact-match dispatch and inactive/removed alarms.

The suite was run before fixing the application: 8 failures exposed rollover and alarm consequences. The same suite passes after the fix. Reports are generated in `target/surefire-reports/`; historical results are in [audit-evidence](audit-evidence/).

GUI checks remain separate. On Windows with a desktop and built JAR, the following optional probe was executed:

```powershell
javac --release 8 -encoding UTF-8 -cp target/weekly-alarm-clock.jar -d target/gui-probe tools/GuiTimingProbe.java
java -cp 'target/weekly-alarm-clock.jar;target/gui-probe' GuiTimingProbe
```

It opens a temporary GUI, checks elapsed time against model progress, alarm indication and continued ticking, then terminates its own process. Before the timer fix: 144 simulated seconds in 2.315 real seconds (failed). After: 2 in 2.337 seconds (passed). This is a coarse startup/timing regression probe, not full interaction or pixel coverage; a loaded desktop can affect scheduling.

## Run

```sh
java -jar target/weekly-alarm-clock.jar
```

The executable manifest launches `counter.JFrameTest`, which opens the `Klocka` window. Native JAR startup was verified.

Use numeric `day:hour:minute:second` input in the GUI, for example `0:6:30:0` for Monday 06:30. The Alarm tab supports adding, showing, removing by the entered time (the original button is labeled **Reset button**) and removing all alarms. Display tabs select digital/analog views.

Run from a terminal and use **Ctrl+C** to fully exit: the original window-close behavior only hides the window and leaves timers running. No data files are needed.

## Docker

Docker provides headless compilation, tests and packaging. The Swing GUI remains native; the image supplies no display server or web service.

```sh
docker build -t weekly-alarm-clock .
docker run --rm --network none weekly-alarm-clock
```

Both commands were executed successfully. The build stage runs `mvn -B clean verify`. The default verification image retains Maven/JDK and dependencies so tests rerun offline. The Maven 3.9.9/Temurin 11 base is pinned by digest, matching the verified infrastructure pattern from GPS; application code is not shared.

Optional artifact export, also verified:

```sh
docker build --target artifacts --output type=local,dest=target/docker .
```

Exports the JAR and test reports. The scratch artifacts stage is not a runnable GUI image. X11/container GUI execution was not configured or claimed working.

## Known limitations

- A simulated clock can drift when Swing's event thread is busy; it is not synchronized to calendar time, time zones or daylight saving.
- GUI close hides rather than exits; Ctrl+C terminates the process. CounterGUI constructs its own clock instead of using its constructor argument.
- The original Set Time handler performs an additional tick after setting. Invalid GUI input handling is inconsistent.
- Numeric Time setters retain modulo semantics; negative numeric values and arbitrary SettableCounter values are not validated. String-based Time parsing does validate its format/ranges.
- Alarm keys depend on mutable Time formatting; mutating a stored alarm's time can make its key stale. Alarm listing is unordered, and same-time alarms replace each other.
- Separate analog/digital timers may render at slightly different instants. Full visual interactions were not automated.
- CircularCounter.toString still dereferences a nullable next counter; it is not used for normal clock display.

These original limitations are recorded for a later, separately scoped pass rather than concealed by the successful build.

## Conservative cleanup

See [CLEANUP.md](CLEANUP.md) for the behavior-preserving quality pass and validation.
