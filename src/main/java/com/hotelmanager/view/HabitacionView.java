package com.hotelmanager.view;

import com.hotelmanager.view.theme.HotelTheme;
import com.hotelmanager.view.components.StatusCellRenderer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

/** Room directory and static detail form for the visual-only frontend. */
public final class HabitacionView extends JPanel {
    public HabitacionView() {
        super(new BorderLayout(0, 22));
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));
        add(createTitle(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = 0;
        left.weightx = 0.58;
        left.weighty = 1;
        left.fill = GridBagConstraints.BOTH;
        left.insets = new Insets(0, 0, 0, 10);
        body.add(createRoomsCard(), left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = 0;
        right.weightx = 0.42;
        right.weighty = 1;
        right.fill = GridBagConstraints.BOTH;
        right.insets = new Insets(0, 10, 0, 0);
        body.add(createRoomFormCard(), right);
        return body;
    }

    private JPanel createRoomsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 24));
        HotelTheme.styleCard(card);

        JPanel filters = new JPanel(new GridLayout(1, 2, 16, 0));
        filters.setOpaque(false);
        filters.add(createFilter("Buscar", "Nº o tipo"));
        filters.add(createFilter("Tipo", "Todos"));
        card.add(filters, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{
                        {"101", "Individual", "1", "$ 45.000", "Disponible"},
                        {"102", "Individual", "1", "$ 45.000", "Ocupada"},
                        {"201", "Doble", "2", "$ 68.000", "Disponible"},
                        {"202", "Doble", "2", "$ 68.000", "Mantenimiento"},
                        {"301", "Triple", "3", "$ 90.000", "Ocupada"},
                        {"401", "Cuádruple", "4", "$ 115.000", "Disponible"}
                },
                new Object[]{"Nº", "Tipo", "Cap.", "Precio / noche", "Estado"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        HotelTheme.styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());
        table.setRowSelectionInterval(2, 2);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFilter(String labelText, String value) {
        JPanel fieldPanel = new JPanel(new BorderLayout(0, 8));
        fieldPanel.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(HotelTheme.bodyFont().deriveFont(16f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        fieldPanel.add(label, BorderLayout.NORTH);

        JTextField field = new JTextField(value);
        HotelTheme.styleField(field);
        fieldPanel.add(field, BorderLayout.CENTER);
        return fieldPanel;
    }

    private JPanel createRoomFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        HotelTheme.styleCard(card);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("Habitación");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        fields.add(heading);
        fields.add(Box.createRigidArea(new Dimension(0, 18)));
        addFormField(fields, "Número", "201");
        fields.add(Box.createRigidArea(new Dimension(0, 16)));
        addFormField(fields, "Tipo", "Doble");
        fields.add(Box.createRigidArea(new Dimension(0, 16)));
        addFormField(fields, "Precio por noche", "68000");
        fields.add(Box.createRigidArea(new Dimension(0, 16)));
        addFormField(fields, "Estado", "Disponible");
        card.add(fields, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 3, 10, 0));
        actions.setOpaque(false);
        actions.add(primaryButton("Guardar"));
        actions.add(secondaryButton("Nueva"));
        actions.add(secondaryButton("Eliminar"));
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void addFormField(JPanel parent, String labelText, String value) {
        JLabel label = new JLabel(labelText);
        label.setFont(HotelTheme.bodyFont().deriveFont(16f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(label);
        parent.add(Box.createRigidArea(new Dimension(0, 7)));

        JTextField field = new JTextField(value);
        HotelTheme.styleField(field);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, HotelTheme.CONTROL_HEIGHT));
        parent.add(field);
    }

    private JLabel createTitle() {
        JLabel title = new JLabel("Habitaciones");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        return title;
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        HotelTheme.stylePrimaryButton(button);
        button.setFont(HotelTheme.bodyFont().deriveFont(14f));
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        HotelTheme.styleSecondaryButton(button);
        button.setFont(HotelTheme.bodyFont().deriveFont(14f));
        return button;
    }
}
