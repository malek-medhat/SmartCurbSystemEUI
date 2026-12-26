package view;

import controller.BookZoneController;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

public class BookZoneView extends JFrame {
    private final BookZoneController controller = new BookZoneController();
    private final JComboBox<String> zoneBox = new JComboBox<>();
    private final JComboBox<Integer> durationBox = new JComboBox<>(new Integer[] {10, 20, 30});

    public BookZoneView() {
        super("Book Zone");
        setLayout(new GridLayout(0, 1, 8, 8));

        for (String zone : controller.getAvailableZones(controller.getVehicleLength())) {
            zoneBox.addItem(zone);
        }

        JButton bookButton = new JButton("Book now");
        bookButton.addActionListener(e -> submitBooking());

        add(new JLabel("Available zones"));
        add(zoneBox);
        add(new JLabel("Duration (minutes)"));
        add(durationBox);
        add(bookButton);

        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void submitBooking() {
        String selected = (String) zoneBox.getSelectedItem();
        if (selected == null) return;
        String zoneID = selected.split(" ")[0];
        int duration = (Integer) durationBox.getSelectedItem();

        String message = controller.createBooking(controller.getDriverID(),
                controller.getVehicleID(), zoneID, LocalDateTime.now(), duration);
        JOptionPane.showMessageDialog(this, message);
    }
}