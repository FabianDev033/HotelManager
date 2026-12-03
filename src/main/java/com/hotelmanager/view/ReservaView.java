package com.hotelmanager.view;

import com.hotelmanager.view.theme.HotelTheme;
import com.hotelmanager.view.components.StatusCellRenderer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Reservation list and filters populated with fixed example rows. */
public final class ReservaView extends JPanel {
    public ReservaView() {
        super(new BorderLayout(0, 22));
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        JLabel title = new JLabel("Reservas");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(createFilters(), BorderLayout.NORTH);
        body.add(createReservationsCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel createFilters() {
        JPanel filters = new JPanel(new GridBagLayout());
        HotelTheme.styleCard(filters);

        JTextField guest = new JTextField("Laura Gómez");
        HotelTheme.styleField(guest);
        addFilter(filters, "Huésped", guest, 0, 0.31);

        JComboBox<String> status = new JComboBox<>(new String[]{"Todas", "Pendiente", "Confirmada", "Cancelada"});
        HotelTheme.styleComboBox(status);
        addFilter(filters, "Estado", status, 1, 0.14);

        JTextField from = new JTextField("01/12/2026");
        HotelTheme.styleField(from);
        addFilter(filters, "Desde", from, 2, 0.22);

        JTextField to = new JTextField("31/12/2026");
        HotelTheme.styleField(to);
        addFilter(filters, "Hasta", to, 3, 0.22);

        JButton search = new JButton("Consultar");
        HotelTheme.stylePrimaryButton(search);
        search.setPreferredSize(new Dimension(145, HotelTheme.CONTROL_HEIGHT));
        GridBagConstraints button = new GridBagConstraints();
        button.gridx = 4;
        button.gridy = 0;
        button.weightx = 0.11;
        button.fill = GridBagConstraints.HORIZONTAL;
        button.anchor = GridBagConstraints.SOUTH;
        button.insets = new Insets(22, 10, 0, 0);
        filters.add(search, button);
        return filters;
    }

    private void addFilter(JPanel parent, String labelText, java.awt.Component field, int column, double weight) {
        JPanel group = new JPanel(new BorderLayout(0, 8));
        group.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(HotelTheme.bodyFont().deriveFont(16f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = 0;
        constraints.weightx = weight;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, column == 0 ? 0 : 10, 0, 0);
        parent.add(group, constraints);
    }

    private JPanel createReservationsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        HotelTheme.styleCard(card);

        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{
                        {"R-0101", "Laura Gómez", "101", "01/12/2026", "03/12/2026", "Confirmada"},
                        {"R-0102", "Martín Pérez", "204", "02/12/2026", "05/12/2026", "Pendiente"},
                        {"R-0103", "Sofía Ruiz", "301", "02/12/2026", "04/12/2026", "Confirmada"},
                        {"R-0104", "Carlos Díaz", "202", "06/12/2026", "09/12/2026", "Cancelada"}
                },
                new Object[]{"Código", "Huésped", "Hab.", "Entrada", "Salida", "Estado"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        HotelTheme.styleTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setRowSelectionInterval(0, 0);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        actions.setOpaque(false);
        JButton create = new JButton("Nueva reserva");
        HotelTheme.stylePrimaryButton(create);
        create.setPreferredSize(new Dimension(200, 48));
        actions.add(create);
        actions.add(secondaryButton("Modificar", 150));
        actions.add(secondaryButton("Cancelar reserva", 220));
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JButton secondaryButton(String text, int width) {
        JButton button = new JButton(text);
        HotelTheme.styleSecondaryButton(button);
        button.setFont(HotelTheme.bodyFont().deriveFont(15f));
        button.setPreferredSize(new Dimension(width, 48));
        return button;
    }
}
