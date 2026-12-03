package com.hotelmanager.view;

import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/** Check-in and check-out panels with the current-stays example table. */
public final class CheckInOutView extends JPanel {
    public CheckInOutView() {
        super(new BorderLayout(0, 22));
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        JLabel title = new JLabel("Check-in / Check-out");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        JPanel forms = new JPanel(new GridLayout(1, 2, 20, 0));
        forms.setOpaque(false);
        forms.add(new CheckInView());
        forms.add(new CheckOutView());
        body.add(forms, BorderLayout.NORTH);
        body.add(createStaysCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel createStaysCard() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        HotelTheme.styleCard(card);

        JLabel heading = new JLabel("Huéspedes alojados");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{
                        {"Julián Soto", "102", "28/11/2026", "01/12/2026"},
                        {"Ana Torres", "301", "29/11/2026", "02/12/2026"}
                },
                new Object[]{"Huésped", "Hab.", "Ingreso", "Salida prevista"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        HotelTheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }
}
