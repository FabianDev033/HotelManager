package com.hotelmanager.view;

import com.hotelmanager.controller.DashboardController;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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
import java.util.Objects;

/** Hotel dashboard populated from persisted application data. */
public final class DashboardView extends JPanel {
    private final DashboardController controller;
    private final JLabel occupancyValue = new JLabel("—");
    private final JLabel availableValue = new JLabel("—");
    private final JLabel activeReservationsValue = new JLabel("—");
    private final JLabel monthlyRevenueValue = new JLabel("—");
    private final JLabel feedback = new JLabel(" ");
    private final JButton refreshButton = new JButton("Actualizar");
    private final DefaultTableModel arrivalsModel = new DefaultTableModel(
            new Object[]{"Huésped", "Habitación", "Salida"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JPanel occupancyRows = new JPanel();

    public DashboardView(DashboardController controller) {
        super(new BorderLayout(0, 22));
        this.controller = Objects.requireNonNull(controller);
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 22));
        content.setOpaque(false);
        content.add(createMetrics(), BorderLayout.NORTH);
        content.add(createDetails(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        refreshButton.addActionListener(event -> actualizar());
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 8));
        header.setOpaque(false);

        JLabel title = new JLabel("Dashboard");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new BorderLayout(12, 0));
        actions.setOpaque(false);
        feedback.setFont(HotelTheme.bodyFont().deriveFont(14f));
        feedback.setForeground(HotelTheme.MUTED_TEXT);
        actions.add(feedback, BorderLayout.CENTER);
        HotelTheme.styleSecondaryButton(refreshButton);
        actions.add(refreshButton, BorderLayout.EAST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel createMetrics() {
        JPanel metrics = new JPanel(new GridLayout(1, 4, 18, 0));
        metrics.setOpaque(false);
        metrics.setPreferredSize(new Dimension(800, 145));
        metrics.add(createMetricCard("Ocupación", occupancyValue));
        metrics.add(createMetricCard("Habitaciones disponibles", availableValue));
        metrics.add(createMetricCard("Reservas activas", activeReservationsValue));
        metrics.add(createMetricCard("Ingresos del mes", monthlyRevenueValue));
        return metrics;
    }

    private JPanel createMetricCard(String labelText, JLabel value) {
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

        value.setFont(HotelTheme.bodyFont().deriveFont(Font.BOLD, 26f));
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

        JTable table = new JTable(arrivalsModel);
        HotelTheme.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel createOccupancyCard() {
        JPanel card = new JPanel(new BorderLayout(0, 20));
        HotelTheme.styleCard(card);

        JLabel heading = new JLabel("Ocupación por tipo");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        occupancyRows.setOpaque(false);
        occupancyRows.setLayout(new BoxLayout(occupancyRows, BoxLayout.Y_AXIS));
        card.add(occupancyRows, BorderLayout.CENTER);
        return card;
    }

    private JPanel createOccupancyRow(String type, int percentage) {
        JPanel row = new JPanel(new BorderLayout(12, 7));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel label = new JLabel(type);
        label.setFont(HotelTheme.bodyFont().deriveFont(15f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        row.add(label, BorderLayout.NORTH);

        JProgressBar progress = new JProgressBar(SwingConstants.HORIZONTAL, 100);
        progress.setValue(percentage);
        progress.setForeground(HotelTheme.PRIMARY);
        progress.setBackground(new java.awt.Color(237, 240, 243));
        progress.setBorderPainted(false);
        progress.setStringPainted(true);
        row.add(progress, BorderLayout.CENTER);
        return row;
    }

    public void actualizar() {
        controller.cargar(this::setLoading, this::mostrarDatos, this::mostrarError);
    }

    private void setLoading(boolean loading) {
        refreshButton.setEnabled(!loading);
        if (loading) {
            feedback.setText("Actualizando…");
            feedback.setForeground(HotelTheme.MUTED_TEXT);
        }
    }

    private void mostrarDatos(DashboardController.DashboardData data) {
        occupancyValue.setText(data.ocupacion());
        availableValue.setText(data.habitacionesDisponibles());
        activeReservationsValue.setText(data.reservasActivas());
        monthlyRevenueValue.setText(data.ingresosMes());

        arrivalsModel.setRowCount(0);
        if (data.llegadas().isEmpty()) {
            arrivalsModel.addRow(new Object[]{"No hay llegadas para hoy", "", ""});
        } else {
            data.llegadas().forEach(arrival -> arrivalsModel.addRow(
                    new Object[]{arrival.huesped(), arrival.habitacion(), arrival.salida()}));
        }

        occupancyRows.removeAll();
        if (data.ocupacionPorTipo().isEmpty()) {
            JLabel empty = new JLabel("No hay tipos de habitación cargados.");
            empty.setForeground(HotelTheme.MUTED_TEXT);
            occupancyRows.add(empty);
        } else {
            for (DashboardController.TypeOccupancy type : data.ocupacionPorTipo()) {
                occupancyRows.add(createOccupancyRow(type.tipo(), type.porcentaje()));
                occupancyRows.add(Box.createRigidArea(new Dimension(0, 12)));
            }
        }
        occupancyRows.revalidate();
        occupancyRows.repaint();
        feedback.setText(" ");
    }

    private void mostrarError(String message) {
        feedback.setText(message);
        feedback.setForeground(HotelTheme.ERROR);
    }
}
