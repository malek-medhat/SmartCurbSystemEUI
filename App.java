import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import view.BookZoneView;
import view.RecurringBookingView;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String[] options = {"Book zone", "Recurring booking"};
            int choice = JOptionPane.showOptionDialog(null, "What do you want to do?", "Parking System",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice == 0) new BookZoneView().setVisible(true);
            if (choice == 1) new RecurringBookingView().setVisible(true);
        });
    }
}