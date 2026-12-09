import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

// Entry point: loads the saved trip from data/trip.txt (or starts an empty one)
// and opens the main window.
public class Main {
    public static void main(String[] args) {
        TripFileStore store = new TripFileStore("data/trip.txt");
        boolean found = store.fileExists();
        Trip trip = store.load();
        // BEYOND CSC110: Swing windows must be created on the "event thread"; invokeLater does that.
        SwingUtilities.invokeLater(() -> openWindow(trip, store, found));
    }

    private static void openWindow(Trip trip, TripFileStore store, boolean found) {
        Theme.apply(); // Sage & Cream colors for every window and pop-up
        MainWindow window = new MainWindow(trip, store);
        window.setVisible(true);
        if (!found) {
            JOptionPane.showMessageDialog(window,
                    "No saved trip found in data/trip.txt, so you're starting with an empty trip.\n"
                    + "Click Save to create the file.",
                    "New trip", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
