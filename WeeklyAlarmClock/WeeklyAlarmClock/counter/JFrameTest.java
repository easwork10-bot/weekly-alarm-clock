package counter;

import GUI.CounterGUI;
import clock.WeekAlarmClock;
import javax.swing.SwingUtilities;

public class JFrameTest {

    public static void main(String[] args) {

        WeekAlarmClock week = new WeekAlarmClock();
        SwingUtilities.invokeLater(() -> new CounterGUI(week));
    }
}
