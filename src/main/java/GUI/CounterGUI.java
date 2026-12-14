package GUI;

import alarm.Alarm;
import alarm.AlarmType;
import clock.WeekAlarmClock;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.util.Collection;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;
import time.Time;
import time.TimeType;

public class CounterGUI extends JFrame {

    private final WeekAlarmClock clock = new WeekAlarmClock();

    private final JTextArea digitalClock = new JTextArea("");

    private final JTextField setTimeDigital = new JTextField("day:hour:min:sec");

    private final JButton setTimeButton = new JButton("Set Time");
    private final JButton removeAllButton = new JButton("Remove All Alarms");
    private final JButton addAlarmButton = new JButton("Add Alarm");
    private final JButton showAlarmButton = new JButton("Show Alarm");
    private final JTextField alarmInput = new JTextField("Enter", 20);
    private final JTextField alarmDisplay = new JTextField("Enter");

    private final JButton removeAlarm = new JButton("Reset button");

    private final JPanel digitalPanel = new JPanel(new BorderLayout());
    private final JPanel analogTab = new JPanel(new BorderLayout());
    private final JPanel resetPanel = new JPanel(new BorderLayout());
    private final JPanel alarmPanel = new JPanel(new GridLayout(2, 2));
    private final JPanel analogPanel = new JPanel(new BorderLayout());
    private final JPanel circle = new CircleView(clock);

    private final JTabbedPane tabs = new JTabbedPane();

    public CounterGUI(WeekAlarmClock weekalarm) {
        super("Klocka");

        digitalClock.setFont(new Font("SansSerif", Font.PLAIN, 48));
        tabs.addTab("Digital Clock", digitalPanel);
        tabs.addTab("Analog Clock", analogTab);
        tabs.addTab("Set Time", resetPanel);
        tabs.addTab("Alarm", alarmPanel);
        alarmPanel.add(alarmInput, BorderLayout.CENTER);
        alarmPanel.add(addAlarmButton, BorderLayout.EAST);
        alarmPanel.add(showAlarmButton, BorderLayout.SOUTH);
        alarmPanel.add(removeAlarm, BorderLayout.EAST);
        alarmPanel.add(removeAllButton, BorderLayout.SOUTH);
        digitalPanel.add(digitalClock, BorderLayout.CENTER);
        digitalPanel.add(alarmDisplay, BorderLayout.SOUTH);
        resetPanel.add(setTimeDigital, BorderLayout.CENTER);
        resetPanel.add(setTimeButton, BorderLayout.EAST);
        analogPanel.add(circle);
        analogTab.add(analogPanel, BorderLayout.CENTER);
        setVisible(true);
        setSize(800, 1000);
        add(tabs);
        Timer timer = new Timer(1000, e -> tickAndUpdateDisplay());

        timer.start();
        setTimeDigital.addActionListener(e -> clock.setTime(new Time(0, 0, 0, 0)));
        addAlarmButton.addActionListener(e -> addAlarmFromInput());
        showAlarmButton.addActionListener(e -> JOptionPane.showInputDialog(clock.getAlarms()));

        removeAlarm.addActionListener(e -> removeAlarm());

        removeAllButton.addActionListener(e -> clock.removeAllAlarms());

        setTimeButton.addActionListener(
                e -> {
                    setDigitalClock();
                    clock.tickTack();
                });
    }

    private void tickAndUpdateDisplay() {
        clock.tickTack();
        digitalClock.setText(clock.getTime().toString());

        TimeType currentTime = clock.getTime();
        int currentDay = currentTime.getDay();
        int currentHour = currentTime.getHour();
        int currentMinute = currentTime.getMinute();
        int currentSecond = currentTime.getSecond();

        Collection<AlarmType> alarms = clock.getAlarms();

        for (AlarmType alarm : alarms) {
            if (alarm.isActive()) {
                TimeType alarmTime = alarm.getTime();
                int alarmDay = alarmTime.getDay();
                int alarmHour = alarmTime.getHour();
                int alarmMinute = alarmTime.getMinute();
                int alarmSecond = alarmTime.getSecond();
                if (alarmDay == currentDay
                        && alarmHour == currentHour
                        && alarmMinute == currentMinute
                        && alarmSecond == currentSecond) {
                    alarmDisplay.setText("Alarm is triggered at " + clock.getAlarms());
                }
            }
        }
    }

    private void setDigitalClock() {
        String input = setTimeDigital.getText();

        String[] components = input.split(":");

        if (components.length == 4) {
            Time time = parseTimeComponents(components);

            clock.setTime(time);
        }
    }

    private void addAlarmFromInput() {
        String input = alarmInput.getText();

        try {
            String[] components = input.split(":");

            if (components.length == 4) {
                Time time = parseTimeComponents(components);

                Alarm alarm = new Alarm(time);
                clock.addAlarm(alarm);
                JOptionPane.showMessageDialog(null, "Alarm added successfully.");
            } else {
                JOptionPane.showMessageDialog(
                        null,
                        "Invalid time format. Please enter time in the format 'day hour:min:sec'");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    null, "Invalid number format. Please enter valid integers.");
        }
    }

    private void removeAlarm() {
        String input = alarmInput.getText();

        try {
            String[] components = input.split(":");
            if (components.length == 4) {
                Time time = parseTimeComponents(components);
                Alarm alarmToRemove = new Alarm(time);
                if (clock.getAlarms() != null) {
                    clock.removeAlarm(alarmToRemove);
                    JOptionPane.showMessageDialog(null, "Alarm removed successfully.");
                } else {
                    JOptionPane.showMessageDialog(null, "Alarm not found.");
                }
            } else {
                JOptionPane.showMessageDialog(
                        null,
                        "Invalid time format. Please enter time in the format 'day:hour:min:sec'");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    null, "Invalid number format. Please enter valid integers.");
        }
    }

    private Time parseTimeComponents(String[] components) {
        int day = Integer.parseInt(components[0].trim());
        int hour = Integer.parseInt(components[1].trim());
        int minute = Integer.parseInt(components[2].trim());
        int second = Integer.parseInt(components[3].trim());
        return new Time(day, hour, minute, second);
    }

    public class CircleView extends JPanel {
        private double secondAngle;
        private double hourAngle;
        private double minuteAngle;

        public CircleView(WeekAlarmClock clock) {
            setBackground(Color.black);
            Timer timer =
                    new Timer(
                            1000,
                            e -> {
                                updateAngle(clock);
                                repaint();
                            });
            timer.start();
        }

        private void updateAngle(WeekAlarmClock clock) {
            TimeType time = clock.getTime();
            int seconds = time.getSecond();
            int minutes = time.getMinute();
            int hours = time.getHour();

            secondAngle = 2 * Math.PI * seconds / 60;
            minuteAngle = 2 * Math.PI * (minutes % 60) / 60 + (secondAngle / 60);
            hourAngle = 2 * Math.PI * (hours % 12) / 12 + (minuteAngle / 12);
        }

        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);

            int width = getWidth();
            int height = getHeight();
            int xCenter = width / 2;
            int yCenter = height / 2;
            int radius = Math.min(width, height) / 2 - 10;
            g.setColor(Color.white);
            g.fillOval(xCenter - radius, yCenter - radius, 2 * radius, 2 * radius);
            g.setColor(Color.black);
            g.drawLine(0, yCenter, width, yCenter);
            g.drawLine(xCenter, 0, xCenter, height);
            drawClockHand(g, xCenter, yCenter, secondAngle, radius, Color.red);
            drawClockHand(g, xCenter, yCenter, minuteAngle, radius, Color.blue);
            drawClockHand(g, xCenter, yCenter, hourAngle, radius, Color.green);
        }

        private void drawClockHand(
                Graphics g, int xCenter, int yCenter, double angle, int length, Color color) {
            int xEnd = (int) (xCenter + length * Math.sin(angle));
            int yEnd = (int) (yCenter - length * Math.cos(angle));

            g.setColor(color);
            g.drawLine(xCenter, yCenter, xEnd, yEnd);
        }
    }
}
