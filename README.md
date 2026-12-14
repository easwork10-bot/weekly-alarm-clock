# Weekly Alarm Clock

A Java Swing desktop application that simulates a weekly clock with digital and analog displays and scheduled alarms. It demonstrates interfaces, object composition, circular counters and event-driven UI code. The simulated time is independent of the operating system clock.

## Features

- Display simulated day, hour, minute and second digitally and with an analog clock face.
- Set the current time and add, list or remove alarms through the GUI.
- Trigger active alarms at an exact weekly time; active alarms recur the following week.
- Pause, resume, reset or count individual counters through the domain API.

## Technologies and architecture

Java SE/Swing, Maven and JUnit 5. The code targets Java 8 bytecode; JDK 11 is the verified build and runtime environment. No external runtime libraries are required.

`WeekAlarmClock` composes four counters: seconds carry to minutes at 60, minutes to hours at 60, hours to days at 24, and days wrap after seven. Monday is day 0 and Sunday day 6. `CircularCounter` implements rollover, direction and pause/resume behavior; `Circularcounter60`, `CircularCounter24` and `Counter7` supply bounds. `CounterType` and `SettableCounterType` define the counter API. `Time`/`TimeType` represent and format a time snapshot.

`AlarmManager` stores `AlarmType` instances in a HashMap keyed by their formatted day/time. `tickTack()` advances one second and then checks for a matching active alarm. `Alarm` prints a notification and `CounterGUI` updates the GUI indication. Alarms remain active after firing; another alarm at the same time replaces the previous one. `CounterGUI` uses Swing listeners and nominal one-second timers for digital/analog updates. `counter.JFrameTest` is the application launcher.

## Project structure

```text
src/main/java/alarm/    Alarm model and manager
src/main/java/clock/    Composed weekly clock
src/main/java/counter/  Circular counters, interfaces and launcher
src/main/java/time/     Time value and interface
src/main/java/GUI/      Swing interface (original package capitalization)
src/test/java/        Domain tests
tools/                Optional native GUI timing probe
docs/                 Historical technical notes and validation logs
```

## Prerequisites and setup

Install JDK 11 and Maven 3.9.9 or compatible versions. A graphical desktop session is needed to run the GUI. Clone the repository and run the commands below from its root; Maven downloads its pinned build plugins and JUnit dependency on first use.

## Build and test

```sh
mvn -B clean test
mvn -B package
```

The 36 headless tests cover time parsing/formatting, counter rollover and direction, clock ticking, alarms and weekly recurrence. Packaging runs the tests again and creates `target/weekly-alarm-clock.jar`. Both commands passed after the source-layout update.

A separate Windows GUI smoke/timing probe can be run after packaging:

```powershell
New-Item -ItemType Directory -Force target/gui-probe | Out-Null
javac --release 8 -encoding UTF-8 -cp target/weekly-alarm-clock.jar -d target/gui-probe tools/GuiTimingProbe.java
java -cp 'target/weekly-alarm-clock.jar;target/gui-probe' GuiTimingProbe
```

It checks window startup, approximately one-second ticking, an alarm indication and continued ticking. It is not a full visual test.

## Run

```sh
java -jar target/weekly-alarm-clock.jar
```

Enter `day:hour:minute:second` in the GUI, for example `0:6:30:0` for Monday 06:30. The Alarm tab provides add, show, remove-by-entered-time (button labeled **Reset button**) and remove-all controls. Run from a terminal; closing the window hides it while timers continue, so use Ctrl+C to end the process.

## Data handling

Alarms and clock state exist only in memory. There are no input datasets, saved alarms, account service or operating-system notifications. This is a simulated desktop clock, not a background alarm service.

## Docker

```sh
docker build -t weekly-alarm-clock .
docker run --rm --network none weekly-alarm-clock
```

The image compiles, tests and packages the program; the default container command reruns the 36 tests offline. It has no display server. Use native Java for the GUI. The image build and offline tests passed after the source-layout update.

## Limitations

Swing timer delays can make simulated time drift. The analog and digital timers are separate. The Set Time button adds an extra tick, and invalid GUI inputs have inconsistent handling. Negative numeric time values are not fully validated. Alarm keys depend on formatted mutable time; changing an alarm's time after insertion can make its key stale. Listing order is unspecified, and the window-close action does not terminate running timers.
