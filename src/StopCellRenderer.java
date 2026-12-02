import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.TableCellRenderer;

// Decides how each cell of the stop table is painted: long text wraps onto the next line
// (the row grows taller to fit), and a "⚠ Re-check" drive is painted red (D20).
// BEYOND CSC110: "extends JTextArea implements TableCellRenderer" is inheritance plus an interface;
// it lets Swing use this text area to draw every cell in the table.
public class StopCellRenderer extends JTextArea implements TableCellRenderer {
    private static final Color RECHECK_RED = new Color(255, 205, 205);

    public StopCellRenderer() {
        setLineWrap(true);
        setWrapStyleWord(true); // break between words, not in the middle of a word
    }

    // Swing calls this once for every cell it draws.
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        String text = "";
        if (value != null) {
            text = value.toString();
        }
        setText(text);
        setFont(table.getFont());
        chooseColors(table, text, isSelected);
        makeRowTallEnough(table, row, column);
        return this;
    }

    // Red for a drive that needs re-checking; otherwise the table's normal (or selected) colors.
    private void chooseColors(JTable table, String text, boolean isSelected) {
        if (text.contains("Re-check")) {
            setBackground(RECHECK_RED);
            setForeground(Color.RED.darker());
        } else if (isSelected) {
            setBackground(table.getSelectionBackground());
            setForeground(table.getSelectionForeground());
        } else {
            setBackground(table.getBackground());
            setForeground(table.getForeground());
        }
    }

    // Measures how tall the wrapped text is at this column's width, and grows the row if needed.
    private void makeRowTallEnough(JTable table, int row, int column) {
        int columnWidth = table.getColumnModel().getColumn(column).getWidth();
        setSize(columnWidth, 1000);
        int neededHeight = getPreferredSize().height;
        if (neededHeight > table.getRowHeight(row)) {
            table.setRowHeight(row, neededHeight);
        }
    }
}
