package com.hotelmanager.view.components;

import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;
import java.awt.Component;
import java.awt.FlowLayout;

/** Renders room and reservation states as compact color badges. */
public final class StatusCellRenderer extends JPanel implements TableCellRenderer {
    private final JLabel badge = new JLabel();

    public StatusCellRenderer() {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setOpaque(true);
        badge.setOpaque(true);
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        add(badge);
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean selected, boolean focused, int row, int column) {
        String status = value == null ? "" : value.toString();
        badge.setText(status);
        badge.setFont(HotelTheme.bodyFont().deriveFont(14f));
        setBackground(selected ? HotelTheme.ROOM_SELECTED : HotelTheme.SURFACE);

        if (selected) {
            badge.setBackground(HotelTheme.ROOM_SELECTED);
            badge.setForeground(HotelTheme.TEXT);
            return this;
        }

        switch (status) {
            case "Disponible", "Confirmada" -> {
                badge.setBackground(HotelTheme.SUCCESS_BACKGROUND);
                badge.setForeground(HotelTheme.SUCCESS_TEXT);
            }
            case "Ocupada", "Pendiente" -> {
                badge.setBackground(HotelTheme.WARNING_BACKGROUND);
                badge.setForeground(HotelTheme.WARNING_TEXT);
            }
            default -> {
                badge.setBackground(HotelTheme.NEUTRAL_BACKGROUND);
                badge.setForeground(HotelTheme.NEUTRAL_TEXT);
            }
        }
        return this;
    }
}
