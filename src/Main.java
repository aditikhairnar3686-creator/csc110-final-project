import javax.swing.SwingUtilities;

// Entry point: creates the trip and opens the main window.
// (Loading the saved trip from data/trip.txt comes later, in feature F7.)
public class Main {
    public static void main(String[] args) {
        Trip trip = new Trip();
        // BEYOND CSC110: Swing windows must be created on the "event thread"; invokeLater does that.
        SwingUtilities.invokeLater(() -> new MainWindow(trip).setVisible(true));
    }
}
