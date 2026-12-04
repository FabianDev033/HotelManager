package com.hotelmanager.view;

import com.hotelmanager.controller.CheckOutController;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

/** Check-out card backed by ongoing stays and account balances. */
public final class CheckOutView extends JPanel {
    private final CheckOutController controller;
    private final Runnable onStayChanged;
    private final Consumer<List<CheckOutController.StayRow>> onStaysLoaded;
    private final JComboBox<CheckOutController.StayRow> stays = new JComboBox<>();
    private final JLabel account = new JLabel(" ");
    private final JLabel feedback = new JLabel(" ");
    private final JButton action = new JButton("Registrar salida");

    public CheckOutView(CheckOutController controller,
                        Runnable onStayChanged,
                        Consumer<List<CheckOutController.StayRow>> onStaysLoaded) {
        super(new BorderLayout(0, 16));
        this.controller = Objects.requireNonNull(controller);
        this.onStayChanged = Objects.requireNonNull(onStayChanged);
        this.onStaysLoaded = Objects.requireNonNull(onStaysLoaded);
        HotelTheme.styleCard(this);

        JLabel heading = new JLabel("Check-out");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new BorderLayout(0, 12));
        fields.setOpaque(false);
        stays.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof CheckOutController.StayRow row
                        ? row.toString() : "No hay estadías en curso");
                return this;
            }
        });
        HotelTheme.styleComboBox(stays);
        fields.add(stays, BorderLayout.NORTH);
        account.setForeground(HotelTheme.MUTED_TEXT);
        fields.add(account, BorderLayout.CENTER);
        feedback.setForeground(HotelTheme.MUTED_TEXT);
        fields.add(feedback, BorderLayout.SOUTH);
        add(fields, BorderLayout.CENTER);

        HotelTheme.stylePrimaryButton(action);
        action.setFont(HotelTheme.bodyFont().deriveFont(16f));
        action.setPreferredSize(new Dimension(400, 48));
        action.addActionListener(event -> registrarSalida());
        stays.addActionListener(event -> actualizarCuenta());
        add(action, BorderLayout.SOUTH);
        action.setEnabled(false);
    }

    public void actualizar() {
        action.setEnabled(false);
        feedback.setText("Cargando estadías…");
        controller.cargar(loading -> {
            stays.setEnabled(!loading);
            if (loading) {
                action.setEnabled(false);
            }
        }, rows -> {
            stays.removeAllItems();
            rows.forEach(stays::addItem);
            action.setEnabled(!rows.isEmpty());
            feedback.setText(rows.isEmpty() ? "No hay check-outs pendientes." : "");
            actualizarCuenta();
            onStaysLoaded.accept(rows);
        }, this::mostrarError);
    }

    private void actualizarCuenta() {
        CheckOutController.StayRow row = (CheckOutController.StayRow) stays.getSelectedItem();
        if (row == null) {
            account.setText("Seleccioná una estadía para consultar el saldo.");
            action.setEnabled(false);
        } else {
            account.setText("Total " + currency(row.total()) + " · Pagado " + currency(row.pagado())
                    + " · Saldo pendiente " + currency(row.saldo()));
            account.setToolTipText("El saldo pendiente queda asociado a la reserva y puede consultarse en Pagos.");
            action.setEnabled(true);
        }
    }

    private void registrarSalida() {
        CheckOutController.StayRow row = (CheckOutController.StayRow) stays.getSelectedItem();
        if (row == null) {
            mostrarError("Seleccioná una estadía en curso.");
            return;
        }
        String pendingBalance = row.saldo() != null && row.saldo().signum() > 0
                ? "\nQuedará un saldo pendiente de " + currency(row.saldo()) + "." : "";
        int answer = JOptionPane.showConfirmDialog(this,
                "¿Registrar la salida de " + row.huesped() + " de la habitación "
                        + row.habitacion() + "?" + pendingBalance,
                "Confirmar check-out", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        action.setEnabled(false);
        controller.registrarSalida(row.reservaId(), loading -> {
            action.setEnabled(!loading && stays.getSelectedItem() != null);
            stays.setEnabled(!loading);
            if (loading) {
                feedback.setText("Registrando salida…");
            }
        }, success -> {
            feedback.setText("Check-out registrado. La habitación pasó a limpieza.");
            feedback.setForeground(HotelTheme.SUCCESS_TEXT);
            onStayChanged.run();
        }, this::mostrarError);
    }

    private String currency(BigDecimal amount) {
        return amount == null ? "—"
                : NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR")).format(amount);
    }

    private void mostrarError(String message) {
        feedback.setText(message);
        feedback.setForeground(HotelTheme.ERROR);
    }
}
