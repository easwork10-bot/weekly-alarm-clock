package time;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Time implements TimeType {

    private int second, minute, hour, day;
    private static final String[] DAY_NAMES = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private boolean hasDay = false;

    public Time(int hour, int minute, int second) {
        setHour(hour);
        setMinute(minute);
        setSecond(second);
    }

    public Time(int day, int hour, int minute, int second) {
        this(hour, minute, second);
        setDay(day);
    }

    public Time(String time) {
        Pattern plainPattern = Pattern.compile("^(2[0-3]|[01]?[0-9]):([0-5]?[0-9]):([0-5]?[0-9])$");
        Matcher plainMatcher = plainPattern.matcher(time);
        Pattern weekDayPattern =
                Pattern.compile(
                        "^(Mon|Tue|Wed|Thu|Fri|Sat|Sun) (2[0-3]|[01]?[0-9]):([0-5]?[0-9]):([0-5]?[0-9])$");
        Matcher weekDayMatcher = weekDayPattern.matcher(time);
        if (weekDayMatcher.find()) {
            String[] parts = time.split(" |:");
            for (int day = 0; day < DAY_NAMES.length; day++) {
                if (DAY_NAMES[day].equals(parts[0])) {
                    setDay(day);
                }
            }
            setHour(Integer.parseInt(parts[1]));
            setMinute(Integer.parseInt(parts[2]));
            setSecond(Integer.parseInt(parts[3]));
        } else if (plainMatcher.find()) {
            String[] parts = time.split(":");
            setHour(Integer.parseInt(parts[0]));
            setMinute(Integer.parseInt(parts[1]));
            setSecond(Integer.parseInt(parts[2]));
        } else {
            throw new RuntimeException("Illegal time format: " + time);
        }
    }

    public int getSecond() {
        return second;
    }

    public void setSecond(int second) {
        this.second = second % 60;
    }

    public int getMinute() {
        return minute;
    }

    public void setMinute(int minute) {
        this.minute = minute % 60;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour % 24;
    }

    public boolean hasDay() {
        return hasDay;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day % 7;
        hasDay = true;
    }

    public String toString() {
        char[] array = new char[12];
        array[0] = DAY_NAMES[day].charAt(0);
        array[1] = DAY_NAMES[day].charAt(1);
        array[2] = DAY_NAMES[day].charAt(2);
        array[3] = ' ';
        array[4] = (char) ('0' + hour / 10);
        array[5] = (char) ('0' + hour % 10);
        array[6] = ':';
        array[7] = (char) ('0' + minute / 10);
        array[8] = (char) ('0' + minute % 10);
        array[9] = ':';
        array[10] = (char) ('0' + second / 10);
        array[11] = (char) ('0' + second % 10);
        return new String(array);
    }
}
