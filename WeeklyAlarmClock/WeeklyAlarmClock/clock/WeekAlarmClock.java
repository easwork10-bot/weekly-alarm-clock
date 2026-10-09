package clock;

import alarm.AlarmManager;
import alarm.AlarmType;
import counter.CircularCounter.Direction;
import counter.CircularCounter24;
import counter.Circularcounter60;
import counter.Counter7;
import counter.SettableCounterType;
import java.util.Collection;
import time.Time;
import time.TimeType;

public class WeekAlarmClock implements AlarmClockType {

    SettableCounterType dag = new Counter7(Direction.INCREASING, null);
    SettableCounterType timme = new CircularCounter24(Direction.INCREASING, dag);
    SettableCounterType minuter = new Circularcounter60(Direction.INCREASING, timme);
    SettableCounterType sekunder = new Circularcounter60(Direction.INCREASING, minuter);
    AlarmManager alarm = new AlarmManager();

    @Override
    public void tickTack() {
        sekunder.count();
        alarm.checkForAlarm(getTime());
    }

    @Override
    public void setTime(TimeType time) {
        dag.setCount(time.getDay());
        timme.setCount(time.getHour());
        minuter.setCount(time.getMinute());
        sekunder.setCount(time.getSecond());
    }

    @Override
    public TimeType getTime() {
        return new Time(dag.getCount(), timme.getCount(), minuter.getCount(), sekunder.getCount());
    }

    @Override
    public void addAlarm(AlarmType larm) {
        alarm.addAlarm(larm);
    }

    @Override
    public void removeAlarm(AlarmType larm) {
        alarm.removeAlarm(larm);
    }

    @Override
    public void removeAllAlarms() {
        alarm.removeAllAlarms();
    }

    @Override
    public Collection<AlarmType> getAlarms() {
        return alarm.getAlarms();
    }
}
