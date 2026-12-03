package com.hotelmanager.view;

import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/** Dashboard made from fixed example values for the visual-only frontend. */
public final class DashboardView extends JPanel {
    public DashboardView() {
        super(new BorderLayout(0, 22));
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        JLabel title = new JLabel("Dashboard");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 22));
        content.setOpaque(false);
        content.add(createMetrics(), BorderLayout.NORTH);
        content.add(createDetails(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel createMetrics() {
        JPanel metrics = new JPanel(new GridLayout(1, 4, 18, 0));
        metrics.setOpaque(false);
        metrics.setPreferredSize(new Dimension(800, 145));
        metrics.add(createMetricCard("Ocupación", "72%"));
        metrics.add(createMetricCard("Habitaciones<br>disponibles", "11"));
        metrics.add(createMetricCard("Reservas activas", "18"));
        metrics.add(createMetricCard("Ingresos del mes", "$ 4.250.000"));
        return metrics;
    }

    private JPanel createMetricCard(String labelText, String valueText) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        HotelTheme.styleCard(card);
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel label = new JLabel("<html>" + labelText + "</html>");
        label.setFont(HotelTheme.bodyFont().deriveFont(16f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        card.add(label);
        card.add(Box.createRigidArea(new Dimension(0, 12)));

        JLabel value = new JLabel(valueText);
        value.setFont(HotelTheme.bodyFont().deriveFont(Font.BOLD, valueText.length() > 8 ? 25f : 32f));
        value.setForeground(HotelTheme.TEXT);
        value.setAlignmentX(LEFT_ALIGNMENT);
        card.add(value);
        return card;
    }

    private JPanel createDetails() {
        JPanel details = new JPanel(new GridLayout(1, 2, 20, 0));
        details.setOpaque(false);
        details.add(createArrivalsCard());
        details.add(createOccupancyCard());
        return details;
    }

    private JPanel createArrivalsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        HotelTheme.styleCard(card);
        card.setMinimumSize(new Dimension(360, 220));

        JLabel heading = new JLabel("Llegadas de hoy");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{
                        {"Laura Gómez", "101", "03/12/2026"},
                        {"Martín Pérez", "204", "05/12/2026"},
                        {"Sofía Ruiz", "301", "04/12/2026"}
                },
                new Object[]{"Huésped", "Habitación", "Salida"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        HotelTheme.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel createOccupancyCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        HotelTheme.styleCard(card);

        JLabel heading = new JLabel("Ocupación por tipo");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        card.add(heading);
        card.add(Box.createRigidArea(new Dimension(0, 22)));

        card.add(createOccupancyRow("Individual", 80));
        card.add(Box.createRigidArea(new Dimension(0, 18)));
        card.add(createOccupancyRow("Doble", 70));
        card.add(Box.createRigidArea(new Dimension(0, 18)));
        card.add(createOccupancyRow("Triple", 60));
        card.add(Box.createRigidArea(new Dimension(0, 18)));
        card.add(createOccupancyRow("Cuádruple", 50));
        return card;
    }

    private JPanel createOccupancyRow(String type, int percentage) {
        JPanel row = new JPanel(new BorderLayout(0, 7));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JLabel label = new JLabel(type);
        label.setFont(HotelTheme.bodyFont().deriveFont(15f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        row.add(label, BorderLayout.NORTH);

        JProgressBar progress = new JProgressBar(SwingConstants.HORIZONTAL, 100);
        progress.setValue(percentage);
        progress.setForeground(HotelTheme.PRIMARY);
        progress.setBackground(new java.awt.Color(237, 240, 243));
        progress.setBorderPainted(false);
        progress.setStringPainted(false);
        progress.setPreferredSize(new Dimension(200, 14));
        row.add(progress, BorderLayout.CENTER);
        return row;
    }
}
