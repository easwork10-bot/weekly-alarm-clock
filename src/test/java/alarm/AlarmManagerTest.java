package alarm;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import time.Time;
import time.TimeType;

class AlarmManagerTest {
    @Test void addsRetrievesAndRemovesByTimeKey() {
        AlarmManager manager = new AlarmManager();
        Alarm a = new Alarm(new Time(0, 6, 0, 0)), b = new Alarm(new Time(4, 6, 0, 0));
        manager.addAlarm(a); manager.addAlarm(b);
        assertEquals(2, manager.getAlarms().size()); assertTrue(manager.getAlarms().contains(a)); assertTrue(manager.getAlarms().contains(b));
        manager.removeAlarm(new Alarm(new Time(0, 6, 0, 0)));
        assertEquals(1, manager.getAlarms().size()); assertTrue(manager.getAlarms().contains(b));
        manager.removeAlarm(a); assertEquals(1, manager.getAlarms().size());
        manager.removeAllAlarms(); assertTrue(manager.getAlarms().isEmpty());
    }
    @Test void sameTimeReplacesEarlierAlarm() {
        AlarmManager manager = new AlarmManager();
        Alarm first = new Alarm(new Time(2, 12, 0, 0)), second = new Alarm(new Time(2, 12, 0, 0));
        manager.addAlarm(first); manager.addAlarm(second);
        assertEquals(1, manager.getAlarms().size()); assertSame(second, manager.getAlarms().iterator().next());
    }
    @Test void dispatchRequiresEveryTimeComponentToMatch() {
        AlarmManager manager = new AlarmManager();
        RecordingAlarm a = new RecordingAlarm(new Time(2, 3, 4, 5)); manager.addAlarm(a);
        manager.checkForAlarm(new Time(1, 3, 4, 5)); manager.checkForAlarm(new Time(2, 2, 4, 5));
        manager.checkForAlarm(new Time(2, 3, 3, 5)); manager.checkForAlarm(new Time(2, 3, 4, 4));
        assertEquals(0, a.calls); manager.checkForAlarm(new Time(2, 3, 4, 5)); assertEquals(1, a.calls);
        assertTrue(a.isActive());
    }
    @Test void inactiveAndRemovedAlarmsAreNotDispatched() {
        AlarmManager manager = new AlarmManager();
        RecordingAlarm a = new RecordingAlarm(new Time(2, 3, 4, 5)); manager.addAlarm(a);
        a.setActive(false); manager.checkForAlarm(a.getTime()); assertEquals(0, a.calls);
        a.setActive(true); manager.checkForAlarm(a.getTime()); assertEquals(1, a.calls);
        manager.removeAllAlarms(); manager.checkForAlarm(a.getTime()); assertEquals(1, a.calls);
    }
    private static class RecordingAlarm extends Alarm {
        int calls;
        RecordingAlarm(TimeType time) { super(time); }
        @Override public void doAlarm() { calls++; }
    }
}
