package com.hotelmanager.view;

import com.hotelmanager.controller.CheckInController;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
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
import java.util.List;
import java.util.Objects;

/** Check-in card backed by confirmed reservations. */
public final class CheckInView extends JPanel {
    private final CheckInController controller;
    private final Runnable onStayChanged;
    private final JComboBox<CheckInController.StayRow> reservations = new JComboBox<>();
    private final JLabel details = new JLabel(" ");
    private final JLabel feedback = new JLabel(" ");
    private final JButton action = new JButton("Registrar ingreso");

    public CheckInView(CheckInController controller, Runnable onStayChanged) {
        super(new BorderLayout(0, 16));
        this.controller = Objects.requireNonNull(controller);
        this.onStayChanged = Objects.requireNonNull(onStayChanged);
        HotelTheme.styleCard(this);

        JLabel heading = new JLabel("Check-in");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new BorderLayout(0, 12));
        fields.setOpaque(false);
        reservations.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof CheckInController.StayRow row
                        ? row.toString() : "No hay reservas confirmadas");
                return this;
            }
        });
        HotelTheme.styleComboBox(reservations);
        fields.add(reservations, BorderLayout.NORTH);
        details.setForeground(HotelTheme.MUTED_TEXT);
        fields.add(details, BorderLayout.CENTER);
        feedback.setForeground(HotelTheme.MUTED_TEXT);
        fields.add(feedback, BorderLayout.SOUTH);
        add(fields, BorderLayout.CENTER);

        HotelTheme.stylePrimaryButton(action);
        action.setFont(HotelTheme.bodyFont().deriveFont(16f));
        action.setPreferredSize(new Dimension(400, 48));
        action.addActionListener(event -> registrarIngreso());
        reservations.addActionListener(event -> actualizarDetalle());
        add(action, BorderLayout.SOUTH);
        action.setEnabled(false);
    }

    public void actualizar() {
        action.setEnabled(false);
        feedback.setText("Cargando reservas confirmadas…");
        controller.cargar(loading -> {
            reservations.setEnabled(!loading);
            if (loading) {
                action.setEnabled(false);
            }
        }, rows -> {
            reservations.removeAllItems();
            rows.forEach(reservations::addItem);
            action.setEnabled(!rows.isEmpty());
            feedback.setText(rows.isEmpty() ? "No hay ingresos pendientes." : "");
            actualizarDetalle();
        }, this::mostrarError);
    }

    private void actualizarDetalle() {
        CheckInController.StayRow row = (CheckInController.StayRow) reservations.getSelectedItem();
        if (row == null) {
            details.setText("Elegí una reserva confirmada.");
            action.setEnabled(false);
        } else {
            details.setText("Habitación " + row.habitacion() + " · Entrada "
                    + row.entrada() + " · Salida prevista " + row.salida());
            action.setEnabled(true);
        }
    }

    private void registrarIngreso() {
        CheckInController.StayRow row = (CheckInController.StayRow) reservations.getSelectedItem();
        if (row == null) {
            mostrarError("Seleccioná una reserva confirmada.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "¿Registrar el ingreso de " + row.huesped() + " a la habitación " + row.habitacion() + "?",
                "Confirmar check-in", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        action.setEnabled(false);
        controller.registrarIngreso(row.reservaId(), loading -> {
            action.setEnabled(!loading && reservations.getSelectedItem() != null);
            reservations.setEnabled(!loading);
            if (loading) {
                feedback.setText("Registrando ingreso…");
            }
        }, success -> {
            feedback.setText("Check-in registrado.");
            feedback.setForeground(HotelTheme.SUCCESS_TEXT);
            onStayChanged.run();
        }, this::mostrarError);
    }

    private void mostrarError(String message) {
        feedback.setText(message);
        feedback.setForeground(HotelTheme.ERROR);
    }
}
