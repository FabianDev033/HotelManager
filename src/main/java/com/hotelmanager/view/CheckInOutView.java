package com.hotelmanager.view;

import com.hotelmanager.controller.CheckInController;
import com.hotelmanager.controller.CheckOutController;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/** Check-in and check-out forms with a live current-stays table. */
public final class CheckInOutView extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    private final CheckInView checkInView;
    private final CheckOutView checkOutView;
    private final DefaultTableModel staysModel = new DefaultTableModel(
            new Object[]{"ID", "Huésped", "Habitación", "Ingreso", "Salida prevista", "Saldo"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable staysTable = new JTable(staysModel);
    private final JLabel tableStatus = new JLabel(" ");

    public CheckInOutView(CheckInController checkInController,
                          CheckOutController checkOutController) {
        super(new BorderLayout(0, 22));
        Objects.requireNonNull(checkInController);
        Objects.requireNonNull(checkOutController);
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        JLabel title = new JLabel("Check-in / Check-out");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        add(title, BorderLayout.NORTH);

        checkInView = new CheckInView(checkInController, this::actualizar);
        checkOutView = new CheckOutView(checkOutController, this::actualizar, this::mostrarEstadias);
        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        JPanel forms = new JPanel(new GridLayout(1, 2, 18, 0));
        forms.setOpaque(false);
        forms.add(checkInView);
        forms.add(checkOutView);
        body.add(forms, BorderLayout.NORTH);
        body.add(createStaysCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel createStaysCard() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        HotelTheme.styleCard(card);

        JLabel heading = new JLabel("Huéspedes alojados");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        HotelTheme.styleTable(staysTable);
        staysTable.removeColumn(staysTable.getColumnModel().getColumn(0));
        JScrollPane scroll = new JScrollPane(staysTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scroll, BorderLayout.CENTER);
        tableStatus.setForeground(HotelTheme.MUTED_TEXT);
        card.add(tableStatus, BorderLayout.SOUTH);
        return card;
    }

    public void actualizar() {
        checkInView.actualizar();
        checkOutView.actualizar();
    }

    private void mostrarEstadias(List<CheckOutController.StayRow> stays) {
        staysModel.setRowCount(0);
        if (stays.isEmpty()) {
            staysModel.addRow(new Object[]{null, "No hay huéspedes alojados", "", "", "", ""});
        } else {
            for (CheckOutController.StayRow stay : stays) {
                staysModel.addRow(new Object[]{stay.reservaId(), stay.huesped(), stay.habitacion(),
                        DATE_FORMAT.format(stay.entrada()), DATE_FORMAT.format(stay.salida()),
                        java.text.NumberFormat.getCurrencyInstance(java.util.Locale.forLanguageTag("es-AR"))
                                .format(stay.saldo())});
            }
        }
        tableStatus.setText(stays.size() + (stays.size() == 1 ? " estadía en curso" : " estadías en curso"));
    }
}
