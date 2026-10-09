package alarm;

import java.util.Collection;
import java.util.HashMap;
import time.TimeType;

public class AlarmManager {
    private final HashMap<String, AlarmType> alarmsByTime = new HashMap<>();

    public void addAlarm(AlarmType alarm) {
        alarmsByTime.put(alarm.getTime().toString(), alarm);
    }

    public void removeAlarm(AlarmType alarm) {
        alarmsByTime.remove(alarm.getTime().toString());
    }

    public void removeAllAlarms() {
        alarmsByTime.clear();
    }

    public Collection<AlarmType> getAlarms() {
        return alarmsByTime.values();
    }

    public void checkForAlarm(TimeType time) {
        AlarmType alarm = alarmsByTime.get(time.toString());
        if (alarm != null && alarm.isActive()) {
            alarm.doAlarm();
        }
    }
}
