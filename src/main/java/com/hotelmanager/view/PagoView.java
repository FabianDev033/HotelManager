package com.hotelmanager.view;

import com.hotelmanager.controller.PagoController;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.model.enums.MetodoPago;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Reservation account and payment registration screen. */
public final class PagoView extends JPanel {
    private final PagoController controller;
    private final JComboBox<PagoController.ReservationOption> reservationField = new JComboBox<>();
    private final JTextField amountField = new JTextField();
    private final JComboBox<MetodoPago> methodField = new JComboBox<>(MetodoPago.values());
    private final JLabel feedback = new JLabel(" ");
    private final JLabel totalValue = new JLabel("—");
    private final JLabel paidValue = new JLabel("—");
    private final JLabel balanceValue = new JLabel("—");
    private final JLabel accountStatus = new JLabel("Seleccioná una reserva para ver la cuenta.");
    private final JButton registerButton = new JButton("Registrar pago");
    private final DefaultTableModel paymentsModel = new DefaultTableModel(
            new Object[]{"Fecha", "Medio de pago", "Monto"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable paymentsTable = new JTable(paymentsModel);
    private boolean populatingReservations;
    private Long requestedReservationId;
    private PagoController.AccountData currentAccount;

    public PagoView(PagoController controller) {
        super(new BorderLayout(0, 22));
        this.controller = Objects.requireNonNull(controller);
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        JLabel title = new JLabel("Pagos");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        JPanel topCards = new JPanel(new GridLayout(1, 2, 18, 0));
        topCards.setOpaque(false);
        topCards.add(createPaymentFormCard());
        topCards.add(createAccountCard());
        // Leave enough room for all three labeled controls and the payment action.
        topCards.setPreferredSize(new Dimension(800, 380));
        body.add(topCards, BorderLayout.NORTH);
        body.add(createPaymentsTableCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        configureRenderers();
        reservationField.addActionListener(event -> {
            if (!populatingReservations) {
                actualizarCuentaSeleccionada();
            }
        });
        registerButton.addActionListener(event -> registrarPago());
    }

    private JPanel createPaymentFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        HotelTheme.styleCard(card);

        JLabel heading = new JLabel("Registrar pago");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        addField(fields, "Reserva", reservationField);
        fields.add(Box.createRigidArea(new Dimension(0, 10)));
        addField(fields, "Monto (ej.: 25000,00)", amountField);
        fields.add(Box.createRigidArea(new Dimension(0, 10)));
        addField(fields, "Medio de pago", methodField);
        card.add(fields, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        feedback.setFont(HotelTheme.bodyFont().deriveFont(13f));
        feedback.setForeground(HotelTheme.MUTED_TEXT);
        footer.add(feedback, BorderLayout.CENTER);
        HotelTheme.stylePrimaryButton(registerButton);
        registerButton.setPreferredSize(new Dimension(200, 46));
        footer.add(registerButton, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);
        registerButton.setEnabled(false);
        return card;
    }

    private JPanel createAccountCard() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        HotelTheme.styleCard(card);

        JLabel heading = new JLabel("Estado de cuenta");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        addSummaryRow(rows, "Total de reserva", totalValue, false);
        addSummaryRow(rows, "Pagado", paidValue, false);
        addSummaryRow(rows, "Saldo pendiente", balanceValue, true);
        accountStatus.setForeground(HotelTheme.MUTED_TEXT);
        accountStatus.setFont(HotelTheme.bodyFont().deriveFont(13f));
        rows.add(accountStatus);
        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    private void addSummaryRow(JPanel parent, String labelText, JLabel amount, boolean emphasized) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        Font font = HotelTheme.bodyFont().deriveFont(emphasized ? Font.BOLD : Font.PLAIN, 16f);

        JLabel label = new JLabel(labelText);
        label.setFont(font);
        label.setForeground(HotelTheme.TEXT);
        row.add(label, BorderLayout.WEST);

        amount.setFont(font);
        amount.setForeground(HotelTheme.TEXT);
        row.add(amount, BorderLayout.EAST);
        parent.add(row);

        JPanel divider = new JPanel();
        divider.setBackground(HotelTheme.BORDER);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(200, 1));
        parent.add(divider);
    }

    private JPanel createPaymentsTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        HotelTheme.styleCard(card);

        JLabel heading = new JLabel("Pagos de la reserva");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        HotelTheme.styleTable(paymentsTable);
        JScrollPane scroll = new JScrollPane(paymentsTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void addField(JPanel parent, String labelText, Component field) {
        JLabel label = new JLabel(labelText);
        label.setFont(HotelTheme.bodyFont().deriveFont(14f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(label);
        parent.add(Box.createRigidArea(new Dimension(0, 6)));
        if (field instanceof JTextField textField) {
            HotelTheme.styleField(textField);
            textField.setMaximumSize(new Dimension(Integer.MAX_VALUE, HotelTheme.CONTROL_HEIGHT));
        } else if (field instanceof JComboBox<?> comboBox) {
            comboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, HotelTheme.CONTROL_HEIGHT));
        }
        if (field instanceof javax.swing.JComponent component) {
            component.setAlignmentX(LEFT_ALIGNMENT);
        }
        parent.add(field);
    }

    private void configureRenderers() {
        reservationField.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof PagoController.ReservationOption option
                        ? option.toString() : "No hay reservas");
                return this;
            }
        });
        HotelTheme.styleComboBox(reservationField);

        methodField.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof MetodoPago method ? methodLabel(method) : "Medio de pago");
                return this;
            }
        });
        HotelTheme.styleComboBox(methodField);
    }

    public void actualizar() {
        setBusy(true);
        controller.cargarReservas(this::setBusy, reservations -> {
            populatingReservations = true;
            reservationField.removeAllItems();
            reservations.forEach(reservationField::addItem);
            populatingReservations = false;
            if (reservations.isEmpty()) {
                mostrarCuenta(null);
                feedback.setText("No hay reservas para consultar.");
                registerButton.setEnabled(false);
            } else {
                actualizarCuentaSeleccionada();
            }
        }, this::mostrarError);
    }

    private void actualizarCuentaSeleccionada() {
        PagoController.ReservationOption selected =
                (PagoController.ReservationOption) reservationField.getSelectedItem();
        if (selected == null) {
            mostrarCuenta(null);
            return;
        }
        requestedReservationId = selected.reserva().getId();
        currentAccount = null;
        mostrarCuenta(null);
        feedback.setText("Cargando cuenta…");
        feedback.setForeground(HotelTheme.MUTED_TEXT);
        registerButton.setEnabled(false);
        controller.cargarCuenta(requestedReservationId, loading -> reservationField.setEnabled(!loading), data -> {
            if (requestedReservationId != null && requestedReservationId.equals(data.reserva().getId())) {
                mostrarCuenta(data);
                feedback.setText(" ");
            }
        }, this::mostrarError);
    }

    private void mostrarCuenta(PagoController.AccountData data) {
        currentAccount = data;
        paymentsModel.setRowCount(0);
        if (data == null) {
            totalValue.setText("—");
            paidValue.setText("—");
            balanceValue.setText("—");
            accountStatus.setText("Seleccioná una reserva para ver la cuenta.");
            registerButton.setEnabled(false);
            return;
        }

        totalValue.setText(currency(data.total()));
        paidValue.setText(currency(data.pagado()));
        balanceValue.setText(currency(data.saldo()));
        if (data.reserva().getEstado() == EstadoReserva.CANCELADA) {
            accountStatus.setText("Reserva cancelada: no se aceptan nuevos pagos.");
        } else if (data.saldo().signum() <= 0) {
            accountStatus.setText("La reserva está saldada.");
        } else {
            accountStatus.setText("Estado de reserva: " + estadoLabel(data.reserva().getEstado()));
        }

        if (data.pagos().isEmpty()) {
            paymentsModel.addRow(new Object[]{"—", "No hay pagos registrados", ""});
        } else {
            for (PagoController.PaymentRow row : data.pagos()) {
                paymentsModel.addRow(new Object[]{row.fecha(), methodLabel(row.metodo()), currency(row.monto())});
            }
        }
        registerButton.setEnabled(data.saldo().signum() > 0
                && data.reserva().getEstado() != EstadoReserva.CANCELADA);
    }

    private void registrarPago() {
        PagoController.ReservationOption selected =
                (PagoController.ReservationOption) reservationField.getSelectedItem();
        if (selected == null || currentAccount == null) {
            mostrarError("Seleccioná una reserva.");
            return;
        }
        BigDecimal amount;
        try {
            amount = parseAmount(amountField.getText());
        } catch (NumberFormatException exception) {
            mostrarError("Ingresá un monto válido, por ejemplo 25000,00.");
            return;
        }
        MetodoPago method = (MetodoPago) methodField.getSelectedItem();
        registerButton.setEnabled(false);
        controller.registrar(selected.reserva().getId(), amount, method, this::setBusy, payment -> {
            amountField.setText("");
            feedback.setText("Pago registrado correctamente.");
            feedback.setForeground(HotelTheme.SUCCESS_TEXT);
            actualizarCuentaSeleccionada();
        }, this::mostrarError);
    }

    private BigDecimal parseAmount(String value) {
        String normalized = value == null ? "" : value.trim().replace(" ", "");
        if (normalized.contains(",")) {
            normalized = normalized.replace(".", "").replace(',', '.');
        }
        return new BigDecimal(normalized);
    }

    private String currency(BigDecimal amount) {
        return amount == null ? "—"
                : NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR")).format(amount);
    }

    private String methodLabel(MetodoPago method) {
        return switch (method) {
            case EFECTIVO -> "Efectivo";
            case TARJETA -> "Tarjeta";
            case TRANSFERENCIA -> "Transferencia";
            case OTRO -> "Otro";
        };
    }

    private String estadoLabel(EstadoReserva state) {
        return switch (state) {
            case PENDIENTE -> "Pendiente";
            case CONFIRMADA -> "Confirmada";
            case EN_CURSO -> "En curso";
            case FINALIZADA -> "Finalizada";
            case CANCELADA -> "Cancelada";
        };
    }

    private void setBusy(boolean busy) {
        reservationField.setEnabled(!busy);
        amountField.setEnabled(!busy);
        methodField.setEnabled(!busy);
        if (busy) {
            registerButton.setEnabled(false);
        } else if (currentAccount != null) {
            registerButton.setEnabled(currentAccount.saldo().signum() > 0
                    && currentAccount.reserva().getEstado() != EstadoReserva.CANCELADA);
        }
    }

    private void mostrarError(String message) {
        feedback.setText(message);
        feedback.setForeground(HotelTheme.ERROR);
    }
}
