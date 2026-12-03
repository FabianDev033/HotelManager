package com.hotelmanager.view;

import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

/** Guest directory view populated with static example rows. */
public final class HuespedView extends JPanel {
    public HuespedView() {
        super(new BorderLayout(0, 22));
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        add(createTitle("Huéspedes"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(createSearchCard(), BorderLayout.NORTH);
        body.add(createGuestTableCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel createSearchCard() {
        JPanel card = new JPanel(new BorderLayout(18, 0));
        HotelTheme.styleCard(card);

        JPanel search = new JPanel(new BorderLayout(0, 8));
        search.setOpaque(false);
        JLabel label = new JLabel("Buscar por nombre o DNI");
        label.setFont(HotelTheme.bodyFont().deriveFont(16f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        search.add(label, BorderLayout.NORTH);

        JTextField field = new JTextField("Gómez");
        HotelTheme.styleField(field);
        search.add(field, BorderLayout.CENTER);
        card.add(search, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 22));
        actions.setOpaque(false);
        actions.add(primaryButton("Buscar"));
        actions.add(secondaryButton("Nuevo"));
        actions.add(secondaryButton("Modificar"));
        actions.add(secondaryButton("Eliminar"));
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel createGuestTableCard() {
        JPanel card = new JPanel(new BorderLayout());
        HotelTheme.styleCard(card);

        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{
                        {"Laura Gómez", "30.456.789", "2657 400100", "laura@correo.com"},
                        {"Martín Pérez", "28.123.456", "2657 400200", "martin@correo.com"},
                        {"Sofía Ruiz", "35.987.654", "2657 400300", "sofia@correo.com"},
                        {"Carlos Díaz", "27.654.321", "2657 400400", "carlos@correo.com"},
                        {"Ana Torres", "33.222.111", "2657 400500", "ana@correo.com"}
                },
                new Object[]{"Nombre", "DNI", "Teléfono", "Email"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        HotelTheme.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setRowSelectionInterval(0, 0);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JLabel createTitle(String text) {
        JLabel title = new JLabel(text);
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        return title;
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        HotelTheme.stylePrimaryButton(button);
        button.setFont(HotelTheme.bodyFont().deriveFont(15f));
        button.setPreferredSize(new Dimension(text.equals("Modificar") ? 120 : 100, 44));
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        HotelTheme.styleSecondaryButton(button);
        button.setFont(HotelTheme.bodyFont().deriveFont(15f));
        button.setPreferredSize(new Dimension(text.equals("Modificar") ? 120 : 100, 44));
        return button;
    }
}
