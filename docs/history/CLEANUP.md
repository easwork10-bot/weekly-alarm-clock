# Conservative code cleanup — 2026-10-09

Baseline: e9d25d5d934bba2704cca2f42093ef209697d255, codex/productionize.

## Changes

- CircularCounter: early return for paused/disabled counters, one countNext helper shared by carry/borrow branches, camelCase instance limit name, final next-counter reference. Replaces statement-by-statement narration with the reason unsupported sizes disable counting.
- Time: conventional DAY_NAMES constant, explicit braces, removes abandoned StringBuffer/String.format implementations and comments duplicating the regex. Parsing, modulo setters and manual character formatting unchanged.
- AlarmManager: final alarmsByTime HashMap, diamond syntax and braces clarify string-keyed dispatch; live values view and replacement behavior retained.
- Alarm: final time reference and simpler concatenation; active state and output unchanged.
- WeekAlarmClock: getTime directly returns the same newly constructed snapshot; imports/formatting cleaned.
- CircularCounter24, Circularcounter60 and SettableCounter: generated constructor comments/redundant import/empty comment removed; historical class names and author attribution retained.
- JFrameTest: unused imports and generated stub comment removed.
- CounterGUI: descriptive private clock/control/panel names and final references; timer body extracted to tickAndUpdateDisplay; three repeated numeric parsing blocks share parseTimeComponents. Simple anonymous listeners become lambdas. Stale debug/dialog code and obvious narration removed. GUI strings, component order, layout, timer start order, 1000 ms intervals, extra Set Time tick and per-action error handling retained.
- Optional GuiTimingProbe updated for the two renamed private reflected fields; assertions unchanged. All modified Java files formatted consistently, without a formatter dependency.

## Intentionally preserved

Custom counters/interfaces/composition; package-visible WeekAlarmClock fields and protected counter fields; public class/method names; CounterGUI's unused constructor argument and internally owned model; modulo/negative-input semantics; reset-to-zero behavior even for decreasing counters; nullable-nextCounter toString limitation; HashMap/live collection behavior; analog math, separate Swing timers, original window close behavior and all existing UI messages. No java.time replacement or new abstraction layer.

## Validation

- Baseline mvn -B test and mvn -B package: PASS, 36 tests.
- Domain/counter group and GUI group: mvn -B test PASS, 36 each.
- Final mvn -B test and mvn -B package: PASS, 36 tests, none added/removed/changed.
- docker build -t weekly-alarm-clock .: PASS, clean verify with 36 tests. Docker infrastructure unchanged.
- Native GuiTimingProbe: PASS; visible window, two domain ticks in 2.31 seconds, matching alarm indication and continued ticking after trigger. This is not exhaustive GUI interaction/pixel verification.
- Full and whitespace-insensitive diffs reviewed; no source deletion or package change.
- Representative logs: audit-evidence/cleanup-validation.txt; full local logs: parent .recovery-inspection.

The local cleanup commit SHA is recorded in the parent CLEANUP_REPORT.md. No push.
