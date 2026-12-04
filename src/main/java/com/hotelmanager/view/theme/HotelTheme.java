package com.hotelmanager.view.theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Font;

/** Shared visual tokens and Swing component styling for Hotel Manager. */
public final class HotelTheme {
    public static final Color BACKGROUND = new Color(245, 247, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color PRIMARY = new Color(47, 96, 139);
    public static final Color PRIMARY_HOVER = new Color(39, 81, 119);
    public static final Color PRIMARY_DISABLED = new Color(222, 232, 241);
    public static final Color PRIMARY_DISABLED_TEXT = new Color(69, 86, 103);
    public static final Color PRIMARY_SELECTED = new Color(230, 239, 248);
    public static final Color ROOM_SELECTED = new Color(218, 233, 247);
    public static final Color TEXT = new Color(35, 44, 54);
    public static final Color MUTED_TEXT = new Color(96, 109, 126);
    public static final Color ERROR = new Color(171, 48, 48);
    public static final Color BORDER = new Color(220, 226, 232);
    public static final Color TABLE_ALTERNATE = new Color(248, 250, 252);
    public static final Color SUCCESS_BACKGROUND = new Color(226, 242, 232);
    public static final Color SUCCESS_TEXT = new Color(34, 112, 64);
    public static final Color WARNING_BACKGROUND = new Color(250, 240, 219);
    public static final Color WARNING_TEXT = new Color(134, 89, 13);
    public static final Color NEUTRAL_BACKGROUND = new Color(237, 240, 243);
    public static final Color NEUTRAL_TEXT = new Color(79, 91, 105);

    public static final int SIDEBAR_WIDTH = 290;
    public static final int PAGE_PADDING = 28;
    public static final int CARD_PADDING = 24;
    public static final int CONTROL_HEIGHT = 42;
    public static final int CORNER_RADIUS = 10;

    private static final Font BODY_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    private static final Font BODY_BOLD_FONT = BODY_FONT.deriveFont(Font.BOLD);

    private HotelTheme() {
    }

    /** Applies a consistent baseline to Swing controls before windows are created. */
    public static void apply() {
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("Button.font", BODY_FONT);
        UIManager.put("Button.background", SURFACE);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("TextField.font", BODY_FONT);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("ComboBox.font", BODY_FONT);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("Table.font", BODY_FONT);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.selectionBackground", PRIMARY_SELECTED);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.font", BODY_BOLD_FONT);
        UIManager.put("TableHeader.foreground", MUTED_TEXT);
    }

    public static Font bodyFont() {
        return BODY_FONT;
    }

    public static Font bodyBoldFont() {
        return BODY_BOLD_FONT;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));
    }

    public static void stylePrimaryButton(JButton button) {
        // Override BasicButtonUI's embossed white-on-white disabled text painting.
        button.setUI(new BasicButtonUI() {
            @Override
            protected void paintText(java.awt.Graphics graphics, javax.swing.AbstractButton currentButton,
                                    java.awt.Rectangle textRect, String text) {
                if (currentButton.isEnabled()) {
                    super.paintText(graphics, currentButton, textRect, text);
                    return;
                }

                graphics.setColor(PRIMARY_DISABLED_TEXT);
                int baseline = textRect.y + graphics.getFontMetrics(currentButton.getFont()).getAscent();
                BasicGraphicsUtils.drawStringUnderlineCharAt(
                        graphics, text, currentButton.getDisplayedMnemonicIndex(), textRect.x, baseline);
            }
        });
        button.setFont(BODY_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        updatePrimaryButtonColors(button);
        button.addPropertyChangeListener("enabled", event -> updatePrimaryButtonColors(button));
    }

    private static void updatePrimaryButtonColors(JButton button) {
        boolean enabled = button.isEnabled();
        button.setBackground(enabled ? PRIMARY : PRIMARY_DISABLED);
        button.setForeground(enabled ? Color.WHITE : PRIMARY_DISABLED_TEXT);
    }

    public static void styleSecondaryButton(JButton button) {
        button.setFont(BODY_FONT);
        button.setForeground(TEXT);
        button.setBackground(SURFACE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(9, 17, 9, 17)));
    }

    public static void styleField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setCaretColor(PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        field.setPreferredSize(new java.awt.Dimension(field.getPreferredSize().width, CONTROL_HEIGHT));
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(BODY_FONT);
        comboBox.setForeground(TEXT);
        comboBox.setBackground(SURFACE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        comboBox.setPreferredSize(new java.awt.Dimension(comboBox.getPreferredSize().width, CONTROL_HEIGHT));
    }

    public static void styleCard(JComponent component) {
        component.setBackground(SURFACE);
        component.setBorder(cardBorder());
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setSelectionBackground(PRIMARY_SELECTED);
        table.setSelectionForeground(TEXT);
        table.setRowHeight(42);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setFont(BODY_BOLD_FONT);
            header.setForeground(MUTED_TEXT);
            header.setBackground(SURFACE);
            header.setReorderingAllowed(false);
        }
    }
}
