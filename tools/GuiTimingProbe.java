import GUI.CounterGUI;
import alarm.Alarm;
import clock.WeekAlarmClock;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import javax.swing.*;
import time.Time;
import time.TimeType;

/** Optional native check; intentionally separate from the headless Maven suite. */
public class GuiTimingProbe {
    public static void main(String[] args) throws Exception {
        ScheduledExecutorService watchdog = Executors.newSingleThreadScheduledExecutor();
        watchdog.schedule(
                () -> {
                    System.err.println("FAIL: GUI probe timeout");
                    System.exit(2);
                },
                15,
                TimeUnit.SECONDS);
        Thread.setDefaultUncaughtExceptionHandler(
                (thread, error) -> {
                    error.printStackTrace();
                    System.exit(2);
                });
        SwingUtilities.invokeAndWait(
                () -> {
                    try {
                        CounterGUI gui = new CounterGUI(new WeekAlarmClock());
                        Field field = CounterGUI.class.getDeclaredField("clock");
                        field.setAccessible(true);
                        WeekAlarmClock model = (WeekAlarmClock) field.get(gui);
                        model.setTime(new Time(0, 0, 0, 0));
                        model.addAlarm(new Alarm(new Time(0, 0, 0, 1)));
                        long started = System.nanoTime();
                        Timer sample =
                                new Timer(
                                        2300,
                                        event -> {
                                            try {
                                                double elapsed =
                                                        (System.nanoTime() - started)
                                                                / 1_000_000_000.0;
                                                TimeType time = model.getTime();
                                                int ticks =
                                                        time.getDay() * 86400
                                                                + time.getHour() * 3600
                                                                + time.getMinute() * 60
                                                                + time.getSecond();
                                                Field displayField =
                                                        CounterGUI.class.getDeclaredField(
                                                                "alarmDisplay");
                                                displayField.setAccessible(true);
                                                String alarmText =
                                                        ((JTextField) displayField.get(gui))
                                                                .getText();
                                                System.out.println(
                                                        "GUI visible: "
                                                                + gui.isShowing()
                                                                + "; elapsed seconds: "
                                                                + elapsed
                                                                + "; domain seconds: "
                                                                + ticks);
                                                System.out.println(
                                                        "Alarm indication: " + alarmText);
                                                // Allow scheduling jitter, but reject a millisecond
                                                // clock; require continued ticking after alarm.
                                                boolean passed =
                                                        gui.isShowing()
                                                                && ticks >= 2
                                                                && ticks <= Math.ceil(elapsed) + 1
                                                                && alarmText.startsWith(
                                                                        "Alarm is triggered at");
                                                gui.dispose();
                                                System.out.println(
                                                        passed
                                                                ? "PASS: nominal one-second clock, alarm indication, continued ticking"
                                                                : "FAIL: GUI clock timing or alarm indication");
                                                System.exit(passed ? 0 : 1);
                                            } catch (Exception error) {
                                                error.printStackTrace();
                                                System.exit(2);
                                            }
                                        });
                        sample.setRepeats(false);
                        sample.start();
                    } catch (Exception error) {
                        throw new RuntimeException(error);
                    }
                });
    }
}
