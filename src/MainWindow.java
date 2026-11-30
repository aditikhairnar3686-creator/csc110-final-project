import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridLayout;

// The main screen. It shows the trip and lets the user change it,
// but every change goes through a Trip method, which checks the rules.
// BEYOND CSC110: "extends JFrame" is inheritance; it makes this class a window.
public class MainWindow extends JFrame {
    private Trip trip;

    private JTextField budgetBox = new JTextField(7);
    private JTextField limitHoursBox = new JTextField(3);
    private JTextField limitMinutesBox = new JTextField(3);
    private JTextField daysBox = new JTextField(3);
    private JLabel budgetValue = new JLabel();
    private JLabel limitValue = new JLabel();
    private JLabel daysValue = new JLabel();

    public MainWindow(Trip trip) {
        super("Mile Marker");
        this.trip = trip;
        add(buildSettingsPanel(), BorderLayout.NORTH);
        add(buildSummaryTable(), BorderLayout.CENTER);
        refresh();
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // The row of boxes for budget, daily drive limit, and number of days.
    private JPanel buildSettingsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Trip settings"));
        panel.add(new JLabel("Budget $"));
        panel.add(budgetBox);
        panel.add(new JLabel("  Daily drive limit"));
        panel.add(limitHoursBox);
        panel.add(new JLabel("h"));
        panel.add(limitMinutesBox);
        panel.add(new JLabel("m"));
        panel.add(new JLabel("  Number of days"));
        panel.add(daysBox);
        JButton applyButton = new JButton("Apply settings");
        // BEYOND CSC110: this "lambda" (e -> ...) is the code that runs when the button is clicked.
        applyButton.addActionListener(e -> applySettings());
        panel.add(applyButton);
        return panel;
    }

    // A two-column table: setting name on the left, its current value on the right.
    private JPanel buildSummaryTable() {
        // BEYOND CSC110: GridLayout(0, 2, ...) lays things out in rows of 2 columns, like a table.
        JPanel table = new JPanel(new GridLayout(0, 2, 30, 8));
        table.setBorder(BorderFactory.createTitledBorder("Current trip settings"));
        table.add(new JLabel("Budget"));
        table.add(budgetValue);
        table.add(new JLabel("Daily drive limit"));
        table.add(limitValue);
        table.add(new JLabel("Trip length"));
        table.add(daysValue);
        // Wrapping it keeps the table small in the top-left instead of stretching to fill the window.
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrapper.add(table);
        return wrapper;
    }

    // Reads the boxes, then asks Trip to change each setting. Stops at the first problem.
    private void applySettings() {
        double budget = readNumber(budgetBox, "Budget");
        if (budget == BAD_NUMBER) {
            return;
        }
        int hours = readWholeNumber(limitHoursBox, "Limit hours");
        if (hours == BAD_NUMBER) {
            return;
        }
        int minutes = readWholeNumber(limitMinutesBox, "Limit minutes");
        if (minutes == BAD_NUMBER) {
            return;
        }
        int days = readWholeNumber(daysBox, "Number of days");
        if (days == BAD_NUMBER) {
            return;
        }
        changeSettings(budget, hours, minutes, days);
    }

    // Asks Trip to make each change; shows the first error Trip sends back.
    private void changeSettings(double budget, int hours, int minutes, int days) {
        if (minutes < 0 || minutes > 59) {
            showError("Limit minutes must be from 0 to 59.");
            return;
        }
        String error = trip.setBudget(budget);
        if (error.equals("")) {
            error = trip.setDailyLimit(hours * 60 + minutes);
        }
        if (error.equals("")) {
            error = trip.setNumDays(days);
        }
        if (!error.equals("")) {
            showError(error);
        }
        refresh();
    }

    private static final int BAD_NUMBER = -999999;

    // Turns the text in a box into a number. Shows an error and returns BAD_NUMBER if it isn't one.
    private double readNumber(JTextField box, String fieldName) {
        // BEYOND CSC110: try/catch lets us handle text like "abc" instead of crashing.
        try {
            return Double.parseDouble(box.getText().trim());
        } catch (NumberFormatException ex) {
            showError(fieldName + " must be a number.");
            return BAD_NUMBER;
        }
    }

    // Same as readNumber, but the text must be a whole number like 6 (not 6.5).
    private int readWholeNumber(JTextField box, String fieldName) {
        // BEYOND CSC110: try/catch lets us handle text like "abc" instead of crashing.
        try {
            return Integer.parseInt(box.getText().trim());
        } catch (NumberFormatException ex) {
            showError(fieldName + " must be a whole number.");
            return BAD_NUMBER;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Can't do that", JOptionPane.ERROR_MESSAGE);
    }

    // Copies the trip's current values onto the screen.
    private void refresh() {
        budgetBox.setText(String.format("%.2f", trip.getBudget()));
        limitHoursBox.setText("" + trip.getDailyLimitMinutes() / 60);
        limitMinutesBox.setText("" + trip.getDailyLimitMinutes() % 60);
        daysBox.setText("" + trip.getNumDays());
        budgetValue.setText(String.format("$%,.2f", trip.getBudget()));
        limitValue.setText(trip.getDailyLimitMinutes() / 60 + "h " + trip.getDailyLimitMinutes() % 60 + "m per day");
        daysValue.setText(trip.getNumDays() + " days");
    }
}
