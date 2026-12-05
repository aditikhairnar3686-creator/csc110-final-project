import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

// The pop-up form for adding or editing a stop. Add asks for name, day, category, cost.
// Edit also has the drive here (miles, hours, minutes), D22. It only reads what the user typed;
// Trip decides if the stop and drive are allowed.
public class StopDialog {
    private JTextField nameBox = new JTextField(15);
    private JTextField dayBox = new JTextField(4);
    // BEYOND CSC110: JComboBox is a dropdown list; <String> means it holds Strings, like ArrayList<String>.
    private JComboBox<String> categoryBox = new JComboBox<String>(Stop.CATEGORIES);
    private JTextField costBox = new JTextField(8);
    private JTextField milesBox = new JTextField(8);
    private JTextField hoursBox = new JTextField(4);
    private JTextField minutesBox = new JTextField(4);
    private JLabel driveHint = new JLabel();
    private boolean showDrive;
    private int day;
    private double cost;
    private boolean changeDrive;
    private double miles;
    private int hours;
    private int minutes;

    // An empty form, for adding a new stop (no drive boxes).
    public StopDialog() {
        dayBox.setText("1");
        costBox.setText("0.00");
        showDrive = false;
    }

    // A form filled in with an existing stop and its drive, for editing it.
    public StopDialog(Stop stop, boolean isFirstStop) {
        nameBox.setText(stop.getName());
        dayBox.setText("" + stop.getDay());
        categoryBox.setSelectedItem(stop.getCategory());
        costBox.setText(String.format("%.2f", stop.getCost()));
        showDrive = true;
        fillDriveBoxes(stop.getLeg(), isFirstStop);
    }

    // OK drives start filled in. Re-check and Not entered drives start blank, with a hint,
    // so the user must type the numbers to confirm them. The first stop has no drive.
    private void fillDriveBoxes(Leg leg, boolean isFirstStop) {
        if (isFirstStop) {
            milesBox.setEnabled(false);
            hoursBox.setEnabled(false);
            minutesBox.setEnabled(false);
            driveHint.setText("Start of the trip: no drive to it.");
        } else if (leg.isCurrent()) {
            milesBox.setText("" + leg.getMiles());
            hoursBox.setText("" + leg.getMinutes() / 60);
            minutesBox.setText("" + leg.getMinutes() % 60);
            driveHint.setText("✓ OK");
        } else if (leg.getStatus().equals(Leg.OUTDATED)) {
            driveHint.setText("⚠ Re-check. Old: " + leg.getMiles() + " mi, "
                    + leg.getMinutes() / 60 + "h " + leg.getMinutes() % 60 + "m");
        } else {
            driveHint.setText("Not entered yet (leave blank to skip).");
        }
    }

    // Shows the form. Returns true if the user clicked OK, false for Cancel.
    // Calling it again shows the same boxes, so what the user typed is kept.
    public boolean showDialog(Component parent, String title) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Name"));
        form.add(nameBox);
        form.add(new JLabel("Day"));
        form.add(dayBox);
        form.add(new JLabel("Category"));
        form.add(categoryBox);
        form.add(new JLabel("Cost $"));
        form.add(costBox);
        if (showDrive) {
            form.add(new JLabel("Drive here:"));
            form.add(driveHint);
            form.add(new JLabel("Miles"));
            form.add(milesBox);
            form.add(new JLabel("Hours"));
            form.add(hoursBox);
            form.add(new JLabel("Minutes"));
            form.add(minutesBox);
        }
        int choice = JOptionPane.showConfirmDialog(parent, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return choice == JOptionPane.OK_OPTION;
    }

    // Turns the typed text into numbers. Returns "" if it all worked, or an error message.
    public String readNumbers() {
        // BEYOND CSC110: try/catch lets us handle text like "abc" instead of crashing.
        try {
            day = Integer.parseInt(dayBox.getText().trim());
        } catch (NumberFormatException ex) {
            return "Day must be a whole number.";
        }
        try {
            cost = Double.parseDouble(costBox.getText().trim());
        } catch (NumberFormatException ex) {
            return "Cost must be a number.";
        }
        return readDrive();
    }

    // If all three drive boxes are blank, the drive is left alone (changeDrive = false).
    // Otherwise a blank box counts as 0, so "95 miles, 2 hours" means 2h 0m.
    private String readDrive() {
        String milesText = milesBox.getText().trim();
        String hoursText = hoursBox.getText().trim();
        String minutesText = minutesBox.getText().trim();
        boolean allBlank = milesText.equals("") && hoursText.equals("") && minutesText.equals("");
        changeDrive = showDrive && !allBlank;
        if (!changeDrive) {
            return "";
        }
        try {
            miles = Double.parseDouble(blankToZero(milesText));
        } catch (NumberFormatException ex) {
            return "Miles must be a number.";
        }
        try {
            hours = Integer.parseInt(blankToZero(hoursText));
            minutes = Integer.parseInt(blankToZero(minutesText));
        } catch (NumberFormatException ex) {
            return "Hours and minutes must be whole numbers.";
        }
        return "";
    }

    private String blankToZero(String text) {
        if (text.equals("")) {
            return "0";
        }
        return text;
    }

    public String getStopName() {
        return nameBox.getText();
    }

    public int getDay() {
        return day;
    }

    public String getCategory() {
        // BEYOND CSC110: "(String)" is a cast: it tells Java the selected item is a String.
        return (String) categoryBox.getSelectedItem();
    }

    public double getCost() {
        return cost;
    }

    public boolean isDriveChanged() {
        return changeDrive;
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
