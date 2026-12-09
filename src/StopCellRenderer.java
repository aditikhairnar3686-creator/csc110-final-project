import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.TableCellRenderer;

// Decides how each cell of the stop table is painted: long text wraps onto the next line
// (the row grows or shrinks to fit), and a "⚠ Re-check" drive is painted soft amber (D20).
// BEYOND CSC110: "extends JTextArea implements TableCellRenderer" is inheritance plus an interface;
// it lets Swing use this text area to draw every cell in the table.
public class StopCellRenderer extends JTextArea implements TableCellRenderer {
    public StopCellRenderer() {
        setLineWrap(true);
        setWrapStyleWord(true); // break between words, not in the middle of a word
        setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8)); // space around the text in each cell
    }

    // Swing calls this once for every cell it draws.
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        String text = "";
        if (value != null) {
            text = value.toString();
        }
        setFont(table.getFont());
        fitRowHeight(table, row);
        setText(text); // fitRowHeight measured other cells, so put this cell's text back
        chooseColors(table, text, isSelected);
        return this;
    }

    // Amber for a drive that needs re-checking; otherwise the table's normal (or selected) colors.
    private void chooseColors(JTable table, String text, boolean isSelected) {
        if (text.contains("Re-check")) {
            setBackground(Theme.AMBER);
            setForeground(Theme.WARNING_TEXT);
        } else if (isSelected) {
            setBackground(table.getSelectionBackground());
            setForeground(table.getSelectionForeground());
        } else {
            setBackground(table.getBackground());
            setForeground(table.getForeground());
        }
    }

    // Sets the row to the height its tallest cell needs, so rows grow when the window
    // gets narrower and shrink back when it gets wider. Never shorter than the table's normal row.
    private void fitRowHeight(JTable table, int row) {
        int tallest = table.getRowHeight();
        for (int column = 0; column < table.getColumnCount(); column++) {
            int height = measureCell(table, row, column);
            if (height > tallest) {
                tallest = height;
            }
        }
        if (tallest != table.getRowHeight(row)) {
            table.setRowHeight(row, tallest);
        }
    }

    // How tall one cell's wrapped text is at its column's current width.
    private int measureCell(JTable table, int row, int column) {
        Object value = table.getValueAt(row, column);
        String text = "";
        if (value != null) {
            text = value.toString();
        }
        setText(text);
        setSize(table.getColumnModel().getColumn(column).getWidth(), 1000);
        return getPreferredSize().height;
    }
}
