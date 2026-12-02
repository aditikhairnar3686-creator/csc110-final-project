import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

// The pop-up form for the drive to a stop: miles, hours, minutes.
// It only reads what the user typed; Trip.setLeg decides if the numbers are allowed.
public class LegDialog {
    private JTextField milesBox = new JTextField(8);
    private JTextField hoursBox = new JTextField(4);
    private JTextField minutesBox = new JTextField(4);
    private double miles;
    private int hours;
    private int minutes;

    // A form filled in with the leg's old numbers (blank if never entered).
    public LegDialog(Leg leg) {
        if (!leg.getStatus().equals(Leg.MISSING)) {
            milesBox.setText("" + leg.getMiles());
            hoursBox.setText("" + leg.getMinutes() / 60);
            minutesBox.setText("" + leg.getMinutes() % 60);
        }
    }

    // Shows the form. Returns true if the user clicked OK, false for Cancel.
    public boolean showDialog(Component parent, String title) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Miles"));
        form.add(milesBox);
        form.add(new JLabel("Hours"));
        form.add(hoursBox);
        form.add(new JLabel("Minutes"));
        form.add(minutesBox);
        int choice = JOptionPane.showConfirmDialog(parent, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return choice == JOptionPane.OK_OPTION;
    }

    // Turns the typed text into numbers. Returns "" if all worked, or an error message.
    public String readNumbers() {
        // BEYOND CSC110: try/catch lets us handle text like "abc" instead of crashing.
        try {
            miles = Double.parseDouble(milesBox.getText().trim());
        } catch (NumberFormatException ex) {
            return "Miles must be a number.";
        }
        try {
            hours = Integer.parseInt(hoursBox.getText().trim());
            minutes = Integer.parseInt(minutesBox.getText().trim());
        } catch (NumberFormatException ex) {
            return "Hours and minutes must be whole numbers.";
        }
        return "";
    }

    public double getMiles() {
        return miles;
    }

    public int getHours() {
        return hours;
    }

    public int getMinutes() {
        return minutes;
    }
}
