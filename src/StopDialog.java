import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

// The pop-up form for adding or editing a stop: name, day, category, cost.
// It only reads what the user typed; Trip decides if the stop is allowed.
public class StopDialog {
    private JTextField nameBox = new JTextField(15);
    private JTextField dayBox = new JTextField(4);
    // BEYOND CSC110: JComboBox is a dropdown list; <String> means it holds Strings, like ArrayList<String>.
    private JComboBox<String> categoryBox = new JComboBox<String>(Stop.CATEGORIES);
    private JTextField costBox = new JTextField(8);
    private int day;
    private double cost;

    // An empty form, for adding a new stop.
    public StopDialog() {
        dayBox.setText("1");
        costBox.setText("0.00");
    }

    // A form filled in with an existing stop, for editing it.
    public StopDialog(Stop stop) {
        nameBox.setText(stop.getName());
        dayBox.setText("" + stop.getDay());
        categoryBox.setSelectedItem(stop.getCategory());
        costBox.setText(String.format("%.2f", stop.getCost()));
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
        int choice = JOptionPane.showConfirmDialog(parent, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return choice == JOptionPane.OK_OPTION;
    }

    // Turns the day and cost text into numbers. Returns "" if both worked, or an error message.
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
        return "";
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
}
