package clock;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import alarm.Alarm;
import time.Time;
import time.TimeType;

class WeekAlarmClockTest {
    // Restores the original commented-out Tid test's explicit set/read intent.
    @Test void explicitTimeCanBeSetAndReadBack() {
        WeekAlarmClock clock = new WeekAlarmClock();
        Time time = new Time(4, 6, 24, 57);
        clock.setTime(time);
        assertTime(clock.getTime(), 4, 6, 24, 57);
        time.setDay(2); time.setHour(3); time.setMinute(12); time.setSecond(27);
        clock.setTime(time);
        assertTime(clock.getTime(), 2, 3, 12, 27);
    }

    // Preserves original Alarm test intent without depending on HashMap order.
    @Test void originalAlarmLifecycle() {
        WeekAlarmClock clock = new WeekAlarmClock();
        Alarm first = new Alarm(new Time(0, 6, 0, 0));
        Alarm second = new Alarm(new Time(4, 6, 0, 0));
        clock.addAlarm(first); clock.addAlarm(second);
        for (int i = 0; i < 64800; i++) clock.tickTack();
        assertEquals(2, clock.getAlarms().size());
        assertTrue(clock.getAlarms().contains(first)); assertTrue(clock.getAlarms().contains(second));
        assertTrue(first.isActive()); assertTrue(second.isActive());
        clock.removeAlarm(first);
        assertEquals(1, clock.getAlarms().size()); assertTrue(clock.getAlarms().contains(second));
        clock.removeAllAlarms(); assertTrue(clock.getAlarms().isEmpty());
        first.setActive(false); second.setActive(false);
        assertFalse(first.isActive()); assertFalse(second.isActive());
    }

    // Preserves Klocka's 1,500,000-tick workload with the specification's 24-hour day.
    @Test void longRunningClockUsesTwentyFourHourDays() {
        WeekAlarmClock clock = new WeekAlarmClock();
        clock.setTime(new Time(0, 0, 0, 0));
        for (int i = 0; i < 1500000; i++) clock.tickTack();
        assertTime(clock.getTime(), 3, 8, 40, 0);
    }

    @ParameterizedTest(name = "{0}:{1}:{2}:{3} -> {4}:{5}:{6}:{7}")
    @CsvSource({
        "0,0,0,0, 0,0,0,1",
        "2,8,4,59, 2,8,5,0",
        "2,8,59,59, 2,9,0,0",
        "2,22,59,59, 2,23,0,0",
        "2,23,59,59, 3,0,0,0",
        "6,23,59,59, 0,0,0,0"
    })
    void oneTickCarriesThroughComposedCounters(int d, int h, int m, int s,
            int nextD, int nextH, int nextM, int nextS) {
        WeekAlarmClock clock = new WeekAlarmClock();
        clock.setTime(new Time(d, h, m, s)); clock.tickTack();
        assertTime(clock.getTime(), nextD, nextH, nextM, nextS);
    }

    @Test void fullWeekReturnsToSameTime() {
        WeekAlarmClock clock = new WeekAlarmClock();
        clock.setTime(new Time(4, 12, 34, 56));
        for (int i = 0; i < 7 * 24 * 60 * 60; i++) clock.tickTack();
        assertTime(clock.getTime(), 4, 12, 34, 56);
    }

    @Test void returnedTimeIsASnapshot() {
        WeekAlarmClock clock = new WeekAlarmClock();
        TimeType snapshot = clock.getTime(); snapshot.setSecond(30);
        assertEquals(0, clock.getTime().getSecond());
        clock.tickTack(); assertEquals(30, snapshot.getSecond());
    }

    @Test void matchingAlarmFiresAndClockContinues() {
        WeekAlarmClock clock = new WeekAlarmClock();
        RecordingAlarm alarm = new RecordingAlarm(new Time(1, 0, 0, 0));
        clock.addAlarm(alarm); clock.setTime(new Time(0, 23, 59, 58));
        clock.tickTack(); assertEquals(0, alarm.calls);
        clock.tickTack(); assertEquals(1, alarm.calls);
        clock.tickTack(); assertEquals(1, alarm.calls);
        assertTime(clock.getTime(), 1, 0, 0, 1);
        assertTrue(alarm.isActive()); assertTrue(clock.getAlarms().contains(alarm));
    }

    @Test void inactiveAlarmDoesNotFire() {
        WeekAlarmClock clock = new WeekAlarmClock();
        RecordingAlarm alarm = new RecordingAlarm(new Time(0, 0, 0, 1));
        alarm.setActive(false); clock.addAlarm(alarm); clock.tickTack();
        assertEquals(0, alarm.calls); assertEquals(1, clock.getTime().getSecond());
    }

    @Test void settingTimeDoesNotDispatchUntilATickMatches() {
        WeekAlarmClock clock = new WeekAlarmClock();
        RecordingAlarm alarm = new RecordingAlarm(new Time(0, 0, 0, 1));
        clock.addAlarm(alarm); clock.setTime(alarm.getTime());
        assertEquals(0, alarm.calls); clock.tickTack(); assertEquals(0, alarm.calls);
        clock.setTime(new Time(0, 0, 0, 0)); clock.tickTack(); assertEquals(1, alarm.calls);
    }

    @Test void activeAlarmRecursNextWeek() {
        WeekAlarmClock clock = new WeekAlarmClock();
        RecordingAlarm alarm = new RecordingAlarm(new Time(0, 0, 0, 1));
        clock.addAlarm(alarm); clock.tickTack(); assertEquals(1, alarm.calls);
        for (int i = 0; i < 7 * 24 * 60 * 60; i++) clock.tickTack();
        assertEquals(2, alarm.calls);
    }

    private static class RecordingAlarm extends Alarm {
        int calls;
        RecordingAlarm(TimeType time) { super(time); }
        @Override public void doAlarm() { calls++; }
    }
    private static void assertTime(TimeType time, int d, int h, int m, int s) {
        assertAll(() -> assertEquals(d, time.getDay(), "day"),
                () -> assertEquals(h, time.getHour(), "hour"),
                () -> assertEquals(m, time.getMinute(), "minute"),
                () -> assertEquals(s, time.getSecond(), "second"));
    }
}
