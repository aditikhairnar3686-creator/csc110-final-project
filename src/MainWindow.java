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
import java.util.ArrayList;
import javax.swing.JComboBox;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

// The main screen. It shows the trip and lets the user change it,
// but every change goes through a Trip method, which checks the rules.
// BEYOND CSC110: "extends JFrame" is inheritance; it makes this class a window.
public class MainWindow extends JFrame {
    private Trip trip;
    private TripFileStore store;

    private JTextField budgetBox = new JTextField(7);
    private JTextField limitHoursBox = new JTextField(3);
    private JTextField limitMinutesBox = new JTextField(3);
    private JTextField daysBox = new JTextField(3);
    private JLabel budgetValue = new JLabel();
    private JLabel limitValue = new JLabel();
    private JLabel daysValue = new JLabel();

    private JLabel milesValue = new JLabel();
    private JLabel driveTimeValue = new JLabel();
    private JLabel costValue = new JLabel();
    private JLabel remainingValue = new JLabel();
    private JLabel budgetCheckValue = new JLabel();
    private JLabel overLimitDaysValue = new JLabel();
    private JLabel incompleteNote = new JLabel();
    // BEYOND CSC110: a JTable shows rows and columns; the DefaultTableModel holds the rows it shows.
    private String[] columnNames = {"#", "Day", "Name", "Category", "Cost", "Drive here (from previous stop)"};
    private DefaultTableModel stopRows = new DefaultTableModel(columnNames, 0);
    private JTable stopTable = new JTable(stopRows);
    // Search + filter (F5). shownStops = the stops in the table right now, in row order.
    private JTextField searchBox = new JTextField(12);
    // BEYOND CSC110: a JComboBox is a drop-down list; <String> means its choices are Strings.
    private JComboBox<String> dayFilter = new JComboBox<String>();
    private JComboBox<String> categoryFilter = new JComboBox<String>();
    private ArrayList<Stop> shownStops = new ArrayList<Stop>();

    public MainWindow(Trip trip, TripFileStore store) {
        super("Mile Marker");
        this.trip = trip;
        this.store = store;
        // A cream background with space around and between the cards.
        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        // BEYOND CSC110: the "content pane" is the area inside the window that add(...) puts things into.
        setContentPane(content);
        add(buildSettingsPanel(), BorderLayout.NORTH);
        add(buildStopsPanel(), BorderLayout.CENTER);
        add(buildSummaryTable(), BorderLayout.EAST);
        refresh();
        setSize(1080, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // The row of boxes for budget, daily drive limit, and number of days.
    private JPanel buildSettingsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        Theme.makeCard(panel, "Trip settings", Theme.POWDER_BLUE);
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
        Theme.makeMainButton(applyButton);
        panel.add(applyButton);
        return panel;
    }

    // The list of stops, with Add / Edit / Remove buttons under it.
    private JPanel buildStopsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        Theme.makeCard(panel, "Stops", Theme.SAGE);
        stopTable.setDefaultEditor(Object.class, null); // rows can't be typed into; use Edit instead
        stopTable.setDefaultRenderer(Object.class, new StopCellRenderer()); // wraps long text, amber Re-check
        panel.add(buildFilterBar(), BorderLayout.NORTH);
        panel.add(buildTableScroller(), BorderLayout.CENTER);
        // BEYOND CSC110: GridLayout(0, 3, ...) puts the buttons in rows of 3, so none get cut off.
        JPanel buttons = new JPanel(new GridLayout(0, 3, 6, 6));
        buttons.setOpaque(false); // see-through, so the white card shows behind the buttons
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
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> saveTrip());
        Theme.makeMainButton(addButton);
        Theme.makeMainButton(saveButton);
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(removeButton);
        buttons.add(upButton);
        buttons.add(downButton);
        buttons.add(saveButton);
        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(buildHelpNote(), BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    // The stop table inside a scroll box, styled to match the white card.
    private JScrollPane buildTableScroller() {
        stopTable.setRowHeight(26);
        stopTable.setShowVerticalLines(false);
        stopTable.getTableHeader().setFont(Theme.BOLD_FONT);
        JScrollPane scroller = new JScrollPane(stopTable);
        scroller.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroller.getViewport().setBackground(Theme.WHITE);
        return scroller;
    }

    // The row above the stop table: search by name, filter by day, filter by category.
    // Changing any of them redraws the table right away.
    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.setOpaque(false);
        bar.add(new JLabel("Search name"));
        bar.add(searchBox);
        bar.add(new JLabel("  Day"));
        bar.add(dayFilter);
        bar.add(new JLabel("  Category"));
        categoryFilter.addItem("All categories");
        for (String category : Stop.CATEGORIES) {
            categoryFilter.addItem(category);
        }
        bar.add(categoryFilter);
        JButton showAllButton = new JButton("Show all");
        bar.add(showAllButton);
        // BEYOND CSC110: these lambdas run when a drop-down choice or the button is clicked.
        dayFilter.addActionListener(e -> refreshStopRows());
        categoryFilter.addActionListener(e -> refreshStopRows());
        showAllButton.addActionListener(e -> clearFilters());
        // BEYOND CSC110: a DocumentListener runs each time the text in the box changes (typing or pasting).
        searchBox.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshStopRows(); }
            public void removeUpdate(DocumentEvent e) { refreshStopRows(); }
            public void changedUpdate(DocumentEvent e) { refreshStopRows(); }
        });
        return bar;
    }

    private void clearFilters() {
        searchBox.setText("");
        dayFilter.setSelectedIndex(0);
        categoryFilter.setSelectedIndex(0);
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
        note.setFont(Theme.BODY_FONT);
        note.setForeground(Theme.MUTED_TEXT);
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

    // The one Edit form (D22): same as addStop, but filled in with the selected stop and its drive.
    private void editStop() {
        int index = getSelectedIndex();
        if (index == -1) {
            showError("Pick a stop first.");
            return;
        }
        Stop stop = trip.getStop(index);
        StopDialog dialog = new StopDialog(stop, index == 0);
        String error;
        do {
            if (!dialog.showDialog(this, "Edit " + stop.getName())) {
                return;
            }
            error = dialog.readNumbers();
            if (error.equals("")) {
                error = trip.editStopAndDrive(index, dialog.getStopName(), dialog.getDay(), dialog.getCategory(),
                        dialog.getCost(), dialog.isDriveChanged(), dialog.getMiles(), dialog.getHours(), dialog.getMinutes());
            }
            if (!error.equals("")) {
                showError(error);
            }
        } while (!error.equals(""));
        refresh();
    }

    // Asks "are you sure?" first. If no stop is picked, Trip.removeStop gives the error instead.
    private void removeStop() {
        int index = getSelectedIndex();
        if (index != -1) {
            String name = trip.getStop(index).getName();
            int answer = JOptionPane.showConfirmDialog(this,
                    "Remove \"" + name + "\" from the trip?",
                    "Remove stop?", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        String error = trip.removeStop(index);
        if (!error.equals("")) {
            showError(error);
        }
        refresh();
    }

    // Moves the selected stop one place up (or down), then keeps it selected
    // so the button can be clicked again.
    private void moveStop(boolean up) {
        int index = getSelectedIndex();
        if (index == -1) {
            showError("Pick a stop first.");
            return;
        }
        Stop moving = trip.getStop(index);
        String error;
        if (up) {
            error = trip.moveUp(index);
        } else {
            error = trip.moveDown(index);
        }
        if (!error.equals("")) {
            showError(error);
            return;
        }
        refresh();
        selectStop(moving);
    }

    // A two-column table: setting name on the left, its current value on the right.
    private JPanel buildSummaryTable() {
        // BEYOND CSC110: GridLayout(0, 2, ...) lays things out in rows of 2 columns, like a table.
        JPanel table = new JPanel(new GridLayout(0, 2, 30, 8));
        Theme.makeCard(table, "Current trip settings", Theme.LAVENDER);
        table.add(new JLabel("Budget"));
        table.add(budgetValue);
        table.add(new JLabel("Daily drive limit"));
        table.add(limitValue);
        table.add(new JLabel("Trip length"));
        table.add(daysValue);
        // BEYOND CSC110: BorderLayout places the settings on top and the summary below it.
        JPanel column = new JPanel(new BorderLayout(0, 12));
        column.add(table, BorderLayout.NORTH);
        column.add(buildTripSummary(), BorderLayout.SOUTH);
        // Wrapping it keeps the column at the top instead of stretching to fill the window.
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(column, BorderLayout.NORTH);
        return wrapper;
    }

    // The F6 summary: totals, budget, days over the limit, and the incomplete warning.
    private JPanel buildTripSummary() {
        JPanel table = new JPanel(new GridLayout(0, 2, 30, 8));
        table.setOpaque(false);
        table.add(new JLabel("Total distance"));
        table.add(milesValue);
        table.add(new JLabel("Total drive time"));
        table.add(driveTimeValue);
        table.add(new JLabel("Planned cost"));
        table.add(costValue);
        table.add(new JLabel("Remaining budget"));
        table.add(remainingValue);
        table.add(new JLabel("Budget check"));
        table.add(budgetCheckValue);
        table.add(new JLabel("Days over drive limit"));
        table.add(overLimitDaysValue);
        JPanel summary = new JPanel(new BorderLayout(0, 10));
        Theme.makeCard(summary, "Trip summary", Theme.BLUSH);
        summary.add(table, BorderLayout.CENTER);
        summary.add(incompleteNote, BorderLayout.SOUTH);
        return summary;
    }

    // Copies the totals from Trip onto the summary labels. Trip does all the adding up.
    private void refreshSummary() {
        milesValue.setText(String.format("%.1f mi", trip.getTotalMiles()));
        driveTimeValue.setText(formatMinutes(trip.getTotalMinutes()));
        costValue.setText(String.format("$%,.2f", trip.getPlannedCost()));
        remainingValue.setText(String.format("$%,.2f", trip.getRemainingBudget()));
        if (trip.isOverBudget()) {
            budgetCheckValue.setText("⚠ Over budget");
            budgetCheckValue.setForeground(Theme.WARNING_TEXT);
            remainingValue.setForeground(Theme.WARNING_TEXT);
        } else {
            budgetCheckValue.setText("✓ Within budget");
            budgetCheckValue.setForeground(Theme.OK_TEXT);
            remainingValue.setForeground(Theme.TEXT);
        }
        refreshOverLimitDays();
        refreshIncompleteNote();
    }

    // Lists every day whose drive time is over the limit, e.g. "Day 2 (7h 45m)".
    private void refreshOverLimitDays() {
        String text = "";
        for (int day = 1; day <= trip.getNumDays(); day++) {
            if (trip.isDayOverLimit(day)) {
                if (!text.equals("")) {
                    text = text + ", ";
                }
                text = text + "Day " + day + " (" + formatMinutes(trip.getDayMinutes(day)) + ")";
            }
        }
        if (text.equals("")) {
            overLimitDaysValue.setText("None");
            overLimitDaysValue.setForeground(Theme.TEXT);
        } else {
            overLimitDaysValue.setText("⚠ " + text);
            overLimitDaysValue.setForeground(Theme.WARNING_TEXT);
        }
    }

    // Warns that the totals leave out drives that are outdated or not entered (D3).
    private void refreshIncompleteNote() {
        if (trip.isIncomplete()) {
            incompleteNote.setText("⚠ Incomplete: " + trip.countOutdatedLegs() + " outdated, "
                    + trip.countMissingLegs() + " missing (not in totals)");
            incompleteNote.setForeground(Theme.WARNING_TEXT);
        } else {
            incompleteNote.setText("✓ All drives entered");
            incompleteNote.setForeground(Theme.OK_TEXT);
        }
    }

    // Turns whole minutes into screen words, e.g. 105 becomes "1h 45m".
    private String formatMinutes(int minutes) {
        return minutes / 60 + "h " + minutes % 60 + "m";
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

    // Writes the whole trip to data/trip.txt and tells the user if it worked.
    private void saveTrip() {
        String result = store.save(trip);
        if (!result.equals("")) {
            showError(result);
            return;
        }
        JOptionPane.showMessageDialog(this, "Trip saved to data/trip.txt.", "Saved", JOptionPane.INFORMATION_MESSAGE);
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
        limitValue.setText(formatMinutes(trip.getDailyLimitMinutes()) + " per day");
        daysValue.setText(trip.getNumDays() + " days");
        refreshSummary();
        refreshDayFilter();
        refreshStopRows();
    }

    // Fills the Day drop-down with "All days", "Day 1" ... up to the trip's number of days.
    // Only rebuilds it when the number of days changed, so the user's choice is kept.
    private void refreshDayFilter() {
        if (dayFilter.getItemCount() == trip.getNumDays() + 1) {
            return;
        }
        dayFilter.removeAllItems();
        dayFilter.addItem("All days");
        for (int day = 1; day <= trip.getNumDays(); day++) {
            dayFilter.addItem("Day " + day);
        }
    }

    // The position in the trip of the stop picked in the table, or -1 if none is picked.
    // The table may be filtered, so row 0 is not always stop 0; we look the stop up instead.
    private int getSelectedIndex() {
        int row = stopTable.getSelectedRow();
        if (row < 0 || row >= shownStops.size()) {
            return -1;
        }
        return trip.getIndexOf(shownStops.get(row));
    }

    // Highlights this stop's row again after the table is rebuilt (if it is still shown).
    private void selectStop(Stop stop) {
        int row = shownStops.indexOf(stop);
        if (row != -1) {
            stopTable.setRowSelectionInterval(row, row);
        }
    }

    // Rebuilds the stop table with only the stops that match the search and filters.
    // The # column is the stop's real place in the trip, even when some stops are hidden.
    private void refreshStopRows() {
        shownStops = trip.getMatchingStops(searchBox.getText(), getDayChoice(), getCategoryChoice());
        stopRows.setRowCount(0);
        for (Stop stop : shownStops) {
            int index = trip.getIndexOf(stop);
            String driveHere = describeLeg(stop.getLeg());
            if (index == 0) {
                driveHere = "(start of trip)";
            }
            Object[] row = {index + 1, stop.getDay(), stop.getName(), stop.getCategory(),
                    String.format("$%,.2f", stop.getCost()), driveHere};
            stopRows.addRow(row);
        }
        if (shownStops.size() == 0 && trip.getStopCount() > 0) {
            Object[] row = {"", "", "No stops match.", "", "", ""};
            stopRows.addRow(row);
        }
    }

    // 0 for "All days", otherwise the day number picked. "Day 3" is item 3 in the list.
    private int getDayChoice() {
        int choice = dayFilter.getSelectedIndex();
        if (choice < 0) {
            return 0;
        }
        return choice;
    }

    // "" for "All categories", otherwise the category picked.
    private String getCategoryChoice() {
        if (categoryFilter.getSelectedIndex() <= 0) {
            return "";
        }
        return (String) categoryFilter.getSelectedItem();
    }

    // The friendly screen words for a leg (D18): "95.0 mi, 1h 45m ✓ OK", "… ⚠ Re-check", or "Not entered".
    private String describeLeg(Leg leg) {
        if (leg.getStatus().equals(Leg.MISSING)) {
            return "Not entered";
        }
        String numbers = leg.getMiles() + " mi, " + formatMinutes(leg.getMinutes());
        if (leg.isCurrent()) {
            return numbers + "  ✓ OK";
        }
        return numbers + "  ⚠ Re-check";
    }
}
