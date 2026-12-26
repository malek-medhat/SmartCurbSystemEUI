package view;

import controller.BookZoneController;
import controller.RecurringBookingController;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

public class RecurringBookingView extends JFrame {
    private final RecurringBookingController controller = new RecurringBookingController();
    private final JComboBox<String> zoneBox = new JComboBox<>();
    private final JComboBox<Integer> durationBox = new JComboBox<>(new Integer[] {10, 20, 30});
    private final JTextField timeField = new JTextField("09:00");
    private final List<JCheckBox> dayBoxes = new ArrayList<>();

    public RecurringBookingView() {
        super("Recurring Booking (next 2 weeks)");
        setLayout(new GridLayout(0, 1, 4, 4));

        BookZoneController zones = new BookZoneController();
        for (String zone : zones.getAvailableZones(zones.getVehicleLength())) {
            zoneBox.addItem(zone);
        }
        add(new JLabel("Zone"));
        add(zoneBox);
        add(new JLabel("Repeat on"));
        for (DayOfWeek day : DayOfWeek.values()) {
            JCheckBox box = new JCheckBox(day.name());
            dayBoxes.add(box);
            add(box);
        }
        add(new JLabel("Start time (HH:mm)"));
        add(timeField);
        add(new JLabel("Duration (minutes)"));
        add(durationBox);
        JButton button = new JButton("Set recurring booking");
        button.addActionListener(e -> submit());
        add(button);

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void submit() {
        List<DayOfWeek> days = new ArrayList<>();
        for (int i = 0; i < dayBoxes.size(); i++) {
            if (dayBoxes.get(i).isSelected()) days.add(DayOfWeek.values()[i]);
        }
        String selected = (String) zoneBox.getSelectedItem();
        if (selected == null || days.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Choose a zone and at least one day");
            return;
        }
        try {
            String result = controller.createRecurringBooking(selected.split(" ")[0], days,
                    LocalTime.parse(timeField.getText()), (Integer) durationBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, result);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Write the time like 09:00");
        }
    }
}
