import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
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
    // BEYOND CSC110: a JTable shows rows and columns; the DefaultTableModel holds the rows it shows.
    private String[] columnNames = {"#", "Day", "Name", "Category", "Cost", "Drive here (from previous stop)"};
    private DefaultTableModel stopRows = new DefaultTableModel(columnNames, 0);
    private JTable stopTable = new JTable(stopRows);

    public MainWindow(Trip trip) {
        super("Mile Marker");
        this.trip = trip;
        add(buildSettingsPanel(), BorderLayout.NORTH);
        add(buildStopsPanel(), BorderLayout.CENTER);
        add(buildSummaryTable(), BorderLayout.EAST);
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

    // The list of stops, with Add / Edit / Remove buttons under it.
    private JPanel buildStopsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Stops"));
        stopTable.setDefaultEditor(Object.class, null); // rows can't be typed into; use Edit instead
        stopTable.setDefaultRenderer(Object.class, new StopCellRenderer()); // wraps long text, red Re-check
        panel.add(new JScrollPane(stopTable), BorderLayout.CENTER);
        // BEYOND CSC110: GridLayout(0, 3, ...) puts the buttons in rows of 3, so none get cut off.
        JPanel buttons = new JPanel(new GridLayout(0, 3, 6, 6));
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton removeButton = new JButton("Remove");
        // BEYOND CSC110: each lambda (e -> ...) is the code that runs when that button is clicked.
        addButton.addActionListener(e -> addStop());
        editButton.addActionListener(e -> editStop());
        removeButton.addActionListener(e -> removeStop());
        JButton upButton = new JButton("Move Up");
        JButton downButton = new JButton("Move Down");
        upButton.addActionListener(e -> moveStop(true));
        downButton.addActionListener(e -> moveStop(false));
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(removeButton);
        buttons.add(upButton);
        buttons.add(downButton);
        JButton driveButton = new JButton("Edit Drive");
        driveButton.addActionListener(e -> editLeg());
        buttons.add(driveButton);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(buildHelpNote(), BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    // The one-line help under the stop buttons. A JTextArea (not a JLabel) so it wraps
    // onto a second line in a narrow window instead of being cut off with "...".
    private JTextArea buildHelpNote() {
        JTextArea note = new JTextArea("Drive here = the drive from the previous stop. "
                + "⚠ Re-check = a stop before it changed, so enter the drive again.");
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setEditable(false);
        note.setOpaque(false);
        note.setFont(new JLabel().getFont());
        return note;
    }

    // Shows the Add Stop form until Trip accepts the stop or the user clicks Cancel.
    private void addStop() {
        StopDialog dialog = new StopDialog();
        String error;
        do {
            if (!dialog.showDialog(this, "Add Stop")) {
                return;
            }
            error = dialog.readNumbers();
            if (error.equals("")) {
                error = trip.addStop(dialog.getStopName(), dialog.getDay(), dialog.getCategory(), dialog.getCost());
            }
            if (!error.equals("")) {
                showError(error);
            }
        } while (!error.equals(""));
        refresh();
    }

    // Same as addStop, but the form starts filled in with the selected stop.
    private void editStop() {
        int index = stopTable.getSelectedRow();
        if (index == -1) {
            showError("Pick a stop first.");
            return;
        }
        StopDialog dialog = new StopDialog(trip.getStop(index));
        String error;
        do {
            if (!dialog.showDialog(this, "Edit Stop")) {
                return;
            }
            error = dialog.readNumbers();
            if (error.equals("")) {
                error = trip.editStop(index, dialog.getStopName(), dialog.getDay(), dialog.getCategory(), dialog.getCost());
            }
            if (!error.equals("")) {
                showError(error);
            }
        } while (!error.equals(""));
        refresh();
    }

    private void removeStop() {
        String error = trip.removeStop(stopTable.getSelectedRow());
        if (!error.equals("")) {
            showError(error);
        }
        refresh();
    }

    // Moves the selected stop one place up (or down), then keeps it selected
    // so the button can be clicked again.
    private void moveStop(boolean up) {
        int index = stopTable.getSelectedRow();
        int newIndex = index + 1;
        String error;
        if (up) {
            newIndex = index - 1;
            error = trip.moveUp(index);
        } else {
            error = trip.moveDown(index);
        }
        if (!error.equals("")) {
            showError(error);
            return;
        }
        refresh();
        stopTable.setRowSelectionInterval(newIndex, newIndex);
    }

    // Shows the drive form for the selected stop until Trip accepts the numbers or the user cancels.
    private void editLeg() {
        int index = stopTable.getSelectedRow();
        if (index == -1) {
            showError("Pick a stop first.");
            return;
        }
        if (index == 0) {
            showError("The first stop is the start of the trip, so there is no drive to it.");
            return;
        }
        Stop stop = trip.getStop(index);
        LegDialog dialog = new LegDialog(stop.getLeg());
        String error;
        do {
            if (!dialog.showDialog(this, "Drive to " + stop.getName())) {
                return;
            }
            error = dialog.readNumbers();
            if (error.equals("")) {
                error = trip.setLeg(index, dialog.getMiles(), dialog.getHours(), dialog.getMinutes());
            }
            if (!error.equals("")) {
                showError(error);
            }
        } while (!error.equals(""));
        refresh();
        stopTable.setRowSelectionInterval(index, index);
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
        refreshStopRows();
    }

    // Rebuilds the stop table from the trip, one row per stop, in trip order.
    private void refreshStopRows() {
        stopRows.setRowCount(0);
        for (int i = 0; i < trip.getStopCount(); i++) {
            Stop stop = trip.getStop(i);
            String driveHere = describeLeg(stop.getLeg());
            if (i == 0) {
                driveHere = "(start of trip)";
            }
            Object[] row = {i + 1, stop.getDay(), stop.getName(), stop.getCategory(),
                    String.format("$%,.2f", stop.getCost()), driveHere};
            stopRows.addRow(row);
        }
    }

    // The friendly screen words for a leg (D18): "95.0 mi, 1h 45m ✓ OK", "… ⚠ Re-check", or "Not entered".
    private String describeLeg(Leg leg) {
        if (leg.getStatus().equals(Leg.MISSING)) {
            return "Not entered";
        }
        String numbers = leg.getMiles() + " mi, " + leg.getMinutes() / 60 + "h " + leg.getMinutes() % 60 + "m";
        if (leg.isCurrent()) {
            return numbers + "  ✓ OK";
        }
        return numbers + "  ⚠ Re-check";
    }
}
