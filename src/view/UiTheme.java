package view;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

public final class UiTheme {
    public static final Color BG_LIGHT = new Color(245, 247, 250);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color NAVY = new Color(24, 39, 64);
    public static final Color ACCENT_ORANGE = new Color(245, 158, 11);
    public static final Color ACCENT_BLUE = new Color(37, 99, 235);
    public static final Color DANGER_RED = new Color(220, 38, 38);
    public static final Color BORDER_GRAY = new Color(209, 213, 219);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 18);
    public static final Font SECTION_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);

    private UiTheme() {
    }

    public static void apply() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("Button.font", BODY_FONT);
        UIManager.put("TextField.font", BODY_FONT);
        UIManager.put("ComboBox.font", BODY_FONT);
        UIManager.put("Table.font", BODY_FONT);
        UIManager.put("TableHeader.font", SECTION_FONT);
    }
}
