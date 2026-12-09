import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

// The app's look in one place: the Sage & Cream colors, the fonts, and small helpers
// that turn a panel into a white "card" or make a button stand out. Only UI classes use it.
public class Theme {
    public static final Color CREAM = new Color(0xF8F6F0);       // window background
    public static final Color WHITE = new Color(0xFFFFFF);       // cards and tables
    public static final Color SAGE = new Color(0xDCEBE4);        // stops, selected row
    public static final Color POWDER_BLUE = new Color(0xDCEAF5); // trip settings
    public static final Color BLUSH = new Color(0xF3DFDC);       // trip summary
    public static final Color LAVENDER = new Color(0xE9E4F4);    // current settings
    public static final Color TEXT = new Color(0x303A36);        // main text
    public static final Color MUTED_TEXT = new Color(0x78827D);  // hints and labels
    public static final Color BORDER = new Color(0xE6EAE7);      // soft lines
    public static final Color AMBER = new Color(0xF5E7C6);       // Re-check background
    public static final Color WARNING_TEXT = new Color(0x8A6116); // warnings: noticeable, not alarming
    public static final Color OK_TEXT = new Color(0x4F7A68);      // ✓ messages (deep sage)

    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font HEADING_FONT = new Font("SansSerif", Font.BOLD, 15);

    // Sets the default colors for every new window and pop-up. Call once, before any window opens.
    public static void apply() {
        // BEYOND CSC110: UIManager holds Swing's default settings; put(...) changes one default for the whole app.
        UIManager.put("Panel.background", CREAM);
        UIManager.put("OptionPane.background", CREAM);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("Table.font", BODY_FONT);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", SAGE);
        UIManager.put("Table.selectionForeground", TEXT);
    }

    // Makes a panel look like a white card: a soft outline, a colored stripe on the left
    // (so each section has its own color), a heading, and space inside.
    public static void makeCard(JComponent panel, String heading, Color stripe) {
        // BEYOND CSC110: a Border is the frame drawn around a panel; "compound" puts one border inside another.
        Border outline = BorderFactory.createLineBorder(BORDER);
        Border colorStripe = BorderFactory.createMatteBorder(0, 5, 0, 0, stripe);
        TitledBorder title = BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(),
                heading, TitledBorder.LEFT, TitledBorder.TOP, HEADING_FONT, TEXT);
        Border padding = BorderFactory.createEmptyBorder(4, 10, 10, 10);
        Border frame = BorderFactory.createCompoundBorder(outline, colorStripe);
        Border inside = BorderFactory.createCompoundBorder(title, padding);
        panel.setBorder(BorderFactory.createCompoundBorder(frame, inside));
        panel.setBackground(WHITE);
        panel.setOpaque(true);
    }

    // The main action buttons (Apply, Add, Save) use bold text so they stand out.
    // The Mac look keeps its own button shape and color, so only the text changes.
    public static void makeMainButton(JButton button) {
        button.setFont(BOLD_FONT);
        button.setForeground(TEXT);
    }
}
