package com.hotelmanager.view;

import com.hotelmanager.controller.ReservaController;
import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.view.components.StatusCellRenderer;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Reservation search, availability, creation and status actions. */
public final class ReservaView extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final ZoneId HOTEL_ZONE = ZoneId.of("America/Argentina/Buenos_Aires");

    private final ReservaController controller;
    private final JTextField guestFilter = new JTextField();
    private final JComboBox<EstadoReserva> statusFilter = new JComboBox<>();
    private final JTextField fromFilter = new JTextField();
    private final JTextField toFilter = new JTextField();
    private final JLabel feedback = new JLabel(" ");
    private final JButton queryButton = new JButton("Consultar");
    private final JButton clearButton = new JButton("Limpiar");
    private final JButton newButton = new JButton("Nueva reserva");
    private final JButton detailButton = new JButton("Ver detalle");
    private final JButton confirmButton = new JButton("Confirmar");
    private final JButton cancelButton = new JButton("Cancelar reserva");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Huésped", "Documento", "Hab.", "Entrada", "Salida", "Personas", "Total", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private List<ReservaController.ReservationRow> reservations = List.of();
    private List<Huesped> guests = List.of();

    public ReservaView(ReservaController controller) {
        super(new BorderLayout(0, 22));
        this.controller = Objects.requireNonNull(controller);
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        JLabel title = new JLabel("Reservas");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(createFilters(), BorderLayout.NORTH);
        body.add(createReservationsCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        queryButton.addActionListener(event -> mostrarFiltradas());
        clearButton.addActionListener(event -> limpiarFiltros());
        guestFilter.addActionListener(event -> mostrarFiltradas());
        fromFilter.addActionListener(event -> mostrarFiltradas());
        toFilter.addActionListener(event -> mostrarFiltradas());
        newButton.addActionListener(event -> abrirAlta());
        detailButton.addActionListener(event -> verDetalle());
        confirmButton.addActionListener(event -> cambiarEstado(true));
        cancelButton.addActionListener(event -> cambiarEstado(false));
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                actualizarAcciones();
            }
        });
    }

    private JPanel createFilters() {
        JPanel filters = new JPanel(new GridBagLayout());
        HotelTheme.styleCard(filters);

        HotelTheme.styleField(guestFilter);
        addFilter(filters, "Huésped / documento", guestFilter, 0, 0.27);

        styleStatusFilter();
        addFilter(filters, "Estado", statusFilter, 1, 0.15);

        HotelTheme.styleField(fromFilter);
        addFilter(filters, "Desde (dd/mm/aaaa)", fromFilter, 2, 0.18);

        HotelTheme.styleField(toFilter);
        addFilter(filters, "Hasta (dd/mm/aaaa)", toFilter, 3, 0.18);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 22));
        actions.setOpaque(false);
        HotelTheme.stylePrimaryButton(queryButton);
        HotelTheme.styleSecondaryButton(clearButton);
        queryButton.setPreferredSize(new Dimension(112, HotelTheme.CONTROL_HEIGHT));
        clearButton.setPreferredSize(new Dimension(90, HotelTheme.CONTROL_HEIGHT));
        actions.add(queryButton);
        actions.add(clearButton);
        GridBagConstraints buttons = new GridBagConstraints();
        buttons.gridx = 4;
        buttons.gridy = 0;
        buttons.weightx = 0.22;
        buttons.fill = GridBagConstraints.HORIZONTAL;
        buttons.anchor = GridBagConstraints.SOUTH;
        buttons.insets = new Insets(0, 8, 0, 0);
        filters.add(actions, buttons);
        return filters;
    }

    private void addFilter(JPanel parent, String labelText, Component field, int column, double weight) {
        JPanel group = new JPanel(new BorderLayout(0, 8));
        group.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(HotelTheme.bodyFont().deriveFont(14f));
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
        JPanel card = new JPanel(new BorderLayout(0, 14));
        HotelTheme.styleCard(card);

        HotelTheme.styleTable(table);
        table.getColumnModel().getColumn(8).setCellRenderer(new StatusCellRenderer());
        table.removeColumn(table.getColumnModel().getColumn(0));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        feedback.setFont(HotelTheme.bodyFont().deriveFont(13f));
        feedback.setForeground(HotelTheme.MUTED_TEXT);
        footer.add(feedback, BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        for (JButton button : List.of(newButton, detailButton, confirmButton, cancelButton)) {
            actions.add(button);
        }
        HotelTheme.stylePrimaryButton(newButton);
        for (JButton button : List.of(detailButton, confirmButton, cancelButton)) {
            HotelTheme.styleSecondaryButton(button);
        }
        newButton.setPreferredSize(new Dimension(160, 46));
        detailButton.setPreferredSize(new Dimension(120, 46));
        confirmButton.setPreferredSize(new Dimension(125, 46));
        cancelButton.setPreferredSize(new Dimension(170, 46));
        footer.add(actions, BorderLayout.SOUTH);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void styleStatusFilter() {
        statusFilter.addItem(null);
        for (EstadoReserva state : EstadoReserva.values()) {
            statusFilter.addItem(state);
        }
        statusFilter.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof EstadoReserva state ? estadoLabel(state) : "Todos");
                return this;
            }
        });
        HotelTheme.styleComboBox(statusFilter);
    }

    private void cargar() {
        setLoading(true);
        controller.cargar(this::setLoading, snapshot -> {
            reservations = snapshot.reservas();
            guests = snapshot.huespedes();
            mostrarFiltradas();
            feedback.setText(reservations.size() + (reservations.size() == 1
                    ? " reserva" : " reservas"));
            feedback.setForeground(HotelTheme.MUTED_TEXT);
        }, this::mostrarError);
    }

    public void actualizar() {
        cargar();
    }

    private void mostrarFiltradas() {
        try {
            LocalDate from = parseOptionalDate(fromFilter.getText());
            LocalDate to = parseOptionalDate(toFilter.getText());
            List<ReservaController.ReservationRow> filtered = controller.filtrar(
                    reservations, guestFilter.getText(), (EstadoReserva) statusFilter.getSelectedItem(), from, to);
            tableModel.setRowCount(0);
            if (filtered.isEmpty()) {
                tableModel.addRow(new Object[]{null, "No hay reservas para estos filtros", "", "", "", "", "", "", ""});
            } else {
                for (ReservaController.ReservationRow row : filtered) {
                    Reserva reserva = row.reserva();
                    tableModel.addRow(new Object[]{reserva.getId(), row.huesped(), row.documento(), row.habitacion(),
                            DATE_FORMAT.format(reserva.getFechaEntrada()), DATE_FORMAT.format(reserva.getFechaSalida()),
                            reserva.getCantidadPersonas(), formatCurrency(reserva.getTotal()),
                            estadoLabel(reserva.getEstado())});
                }
            }
            feedback.setText(filtered.size() + (filtered.size() == 1 ? " resultado" : " resultados"));
            feedback.setForeground(HotelTheme.MUTED_TEXT);
            actualizarAcciones();
        } catch (DateTimeParseException exception) {
            mostrarError("Usá el formato de fecha dd/mm/aaaa.");
        } catch (IllegalArgumentException exception) {
            mostrarError(exception.getMessage());
        }
    }

    private LocalDate parseOptionalDate(String value) {
        return value == null || value.isBlank() ? null : LocalDate.parse(value.trim(), DATE_FORMAT);
    }

    private void limpiarFiltros() {
        guestFilter.setText("");
        statusFilter.setSelectedItem(null);
        fromFilter.setText("");
        toFilter.setText("");
        mostrarFiltradas();
    }

    private void actualizarAcciones() {
        Reserva selected = reservaSeleccionada();
        boolean pending = selected != null && selected.getEstado() == EstadoReserva.PENDIENTE;
        boolean cancellable = pending || selected != null
                && selected.getEstado() == EstadoReserva.CONFIRMADA;
        detailButton.setEnabled(selected != null);
        confirmButton.setEnabled(pending);
        cancelButton.setEnabled(cancellable);
    }

    private Reserva reservaSeleccionada() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(selectedRow);
        Object idValue = tableModel.getValueAt(modelRow, 0);
        if (!(idValue instanceof Number number)) {
            return null;
        }
        Long id = number.longValue();
        return reservations.stream().map(ReservaController.ReservationRow::reserva)
                .filter(reserva -> id.equals(reserva.getId())).findFirst().orElse(null);
    }

    private void verDetalle() {
        Reserva selected = reservaSeleccionada();
        if (selected == null) {
            mostrarError("Seleccioná una reserva para ver el detalle.");
            return;
        }
        ReservaController.ReservationRow row = reservations.stream()
                .filter(item -> item.reserva().getId().equals(selected.getId())).findFirst().orElseThrow();
        String details = "Huésped: " + row.huesped() + "\nDocumento: " + row.documento()
                + "\nHabitación: " + row.habitacion()
                + "\nEntrada: " + DATE_FORMAT.format(selected.getFechaEntrada())
                + "\nSalida: " + DATE_FORMAT.format(selected.getFechaSalida())
                + "\nPersonas: " + selected.getCantidadPersonas()
                + "\nTotal: " + formatCurrency(selected.getTotal())
                + "\nEstado: " + estadoLabel(selected.getEstado());
        JOptionPane.showMessageDialog(this, details, "Detalle de reserva", JOptionPane.INFORMATION_MESSAGE);
    }

    private void cambiarEstado(boolean confirmar) {
        Reserva selected = reservaSeleccionada();
        if (selected == null) {
            mostrarError("Seleccioná una reserva.");
            return;
        }
        String action = confirmar ? "confirmar" : "cancelar";
        int answer = JOptionPane.showConfirmDialog(this,
                "¿Querés " + action + " la reserva seleccionada?",
                confirmar ? "Confirmar reserva" : "Cancelar reserva",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        setLoading(true);
        java.util.function.Consumer<Boolean> success = changed -> {
            if (changed) {
                feedback.setText(confirmar ? "Reserva confirmada." : "Reserva cancelada.");
                feedback.setForeground(HotelTheme.SUCCESS_TEXT);
                cargar();
            } else {
                mostrarError("La reserva no se pudo actualizar.");
            }
        };
        if (confirmar) {
            controller.confirmar(selected.getId(), this::setLoading, success, this::mostrarError);
        } else {
            controller.cancelar(selected.getId(), this::setLoading, success, this::mostrarError);
        }
    }

    private void abrirAlta() {
        if (guests.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Primero registrá un huésped en la sección Huéspedes.",
                    "No hay huéspedes", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Nueva reserva", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JComboBox<Huesped> guestField = new JComboBox<>(guests.toArray(Huesped[]::new));
        guestField.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Huesped guest) {
                    setText(guest.getNombre() + " " + guest.getApellido() + " · " + guest.getDocumento());
                }
                return this;
            }
        });
        HotelTheme.styleComboBox(guestField);

        LocalDate today = LocalDate.now(HOTEL_ZONE);
        JTextField entryField = new JTextField(DATE_FORMAT.format(today));
        JTextField departureField = new JTextField(DATE_FORMAT.format(today.plusDays(1)));
        HotelTheme.styleField(entryField);
        HotelTheme.styleField(departureField);
        JSpinner peopleField = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        JLabel availabilityMessage = new JLabel("Buscá disponibilidad para elegir una habitación.");
        availabilityMessage.setForeground(HotelTheme.MUTED_TEXT);
        JComboBox<ReservaController.RoomOption> roomsField = new JComboBox<>();
        roomsField.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ReservaController.RoomOption option) {
                    setText(roomOptionLabel(option));
                }
                return this;
            }
        });
        HotelTheme.styleComboBox(roomsField);
        roomsField.setEnabled(false);
        JLabel estimate = new JLabel("Total estimado: —");
        estimate.setForeground(HotelTheme.TEXT);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
        addDialogField(fields, "Huésped", guestField, 0);
        addDialogField(fields, "Entrada (dd/mm/aaaa)", entryField, 1);
        addDialogField(fields, "Salida (dd/mm/aaaa)", departureField, 2);
        addDialogField(fields, "Personas", peopleField, 3);
        addDialogField(fields, "Habitación disponible", roomsField, 4);
        addDialogField(fields, "", estimate, 5);
        addDialogField(fields, "", availabilityMessage, 6);

        JButton search = new JButton("Buscar disponibilidad");
        JButton save = new JButton("Crear reserva");
        JButton close = new JButton("Cerrar");
        HotelTheme.stylePrimaryButton(search);
        HotelTheme.stylePrimaryButton(save);
        HotelTheme.styleSecondaryButton(close);
        save.setEnabled(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBorder(BorderFactory.createEmptyBorder(0, 24, 20, 24));
        actions.add(close);
        actions.add(search);
        actions.add(save);

        roomsField.addActionListener(event -> {
            ReservaController.RoomOption option = (ReservaController.RoomOption) roomsField.getSelectedItem();
            boolean selected = option != null;
            save.setEnabled(selected);
            estimate.setText("Total estimado: " + (selected
                    ? calcularEstimado(option, entryField.getText(), departureField.getText()) : "—"));
        });
        Runnable invalidateAvailability = () -> {
            roomsField.removeAllItems();
            roomsField.setEnabled(false);
            save.setEnabled(false);
            estimate.setText("Total estimado: —");
            availabilityMessage.setText("Los datos cambiaron; volvé a buscar disponibilidad.");
        };
        DocumentListener dateChangeListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                invalidateAvailability.run();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                invalidateAvailability.run();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                invalidateAvailability.run();
            }
        };
        entryField.getDocument().addDocumentListener(dateChangeListener);
        departureField.getDocument().addDocumentListener(dateChangeListener);
        peopleField.addChangeListener(event -> invalidateAvailability.run());
        search.addActionListener(event -> {
            try {
                LocalDate entry = LocalDate.parse(entryField.getText().trim(), DATE_FORMAT);
                LocalDate departure = LocalDate.parse(departureField.getText().trim(), DATE_FORMAT);
                int people = (Integer) peopleField.getValue();
                save.setEnabled(false);
                roomsField.removeAllItems();
                roomsField.setEnabled(false);
                availabilityMessage.setText("Buscando…");
                search.setEnabled(false);
                controller.buscarDisponibles(entry, departure, people, loading -> {
                    search.setEnabled(!loading);
                    entryField.setEnabled(!loading);
                    departureField.setEnabled(!loading);
                    peopleField.setEnabled(!loading);
                }, options -> {
                    if (options.isEmpty()) {
                        availabilityMessage.setText("No hay habitaciones disponibles para esas fechas y capacidad.");
                    } else {
                        options.forEach(roomsField::addItem);
                        roomsField.setSelectedIndex(-1);
                        roomsField.setEnabled(true);
                        availabilityMessage.setText(options.size() + " habitaciones disponibles.");
                    }
                }, message -> availabilityMessage.setText(message));
            } catch (DateTimeParseException exception) {
                availabilityMessage.setText("Usá el formato de fecha dd/mm/aaaa.");
            }
        });
        close.addActionListener(event -> dialog.dispose());
        save.addActionListener(event -> {
            Huesped guest = (Huesped) guestField.getSelectedItem();
            ReservaController.RoomOption room = (ReservaController.RoomOption) roomsField.getSelectedItem();
            if (guest == null || room == null) {
                availabilityMessage.setText("Elegí un huésped y una habitación disponible.");
                return;
            }
            try {
                LocalDate entry = LocalDate.parse(entryField.getText().trim(), DATE_FORMAT);
                LocalDate departure = LocalDate.parse(departureField.getText().trim(), DATE_FORMAT);
                int people = (Integer) peopleField.getValue();
                controller.crear(guest.getId(), room.habitacion().getId(), entry, departure, people,
                        loading -> {
                            save.setEnabled(!loading);
                            close.setEnabled(!loading);
                            search.setEnabled(!loading);
                            availabilityMessage.setText(loading ? "Creando reserva…" : " ");
                        }, created -> {
                            dialog.dispose();
                            feedback.setText("Reserva " + created.getId() + " creada como pendiente.");
                            feedback.setForeground(HotelTheme.SUCCESS_TEXT);
                            cargar();
                        }, availabilityMessage::setText);
            } catch (DateTimeParseException exception) {
                availabilityMessage.setText("Usá el formato de fecha dd/mm/aaaa.");
            }
        });

        dialog.setLayout(new BorderLayout());
        dialog.add(fields, BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.setMinimumSize(new Dimension(650, 600));
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addDialogField(JPanel panel, String labelText, Component field, int row) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(0, 0, 10, 12);
        JLabel label = new JLabel(labelText);
        label.setForeground(HotelTheme.MUTED_TEXT);
        panel.add(label, labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(0, 0, 10, 0);
        if (field instanceof JTextField textField) {
            HotelTheme.styleField(textField);
        }
        panel.add(field, fieldConstraints);
    }

    private String roomOptionLabel(ReservaController.RoomOption option) {
        String type = option.tipo() == null ? "Tipo " + option.habitacion().getTipoId() : option.tipo().getNombre();
        String capacity = option.tipo() == null ? "—" : String.valueOf(option.tipo().getCapacidad());
        String price = option.tipo() == null ? "—" : formatCurrency(option.tipo().getPrecioPorNoche());
        return "N° " + option.habitacion().getNumero() + " · " + type
                + " · capacidad " + capacity + " · " + price + " / noche";
    }

    private String calcularEstimado(ReservaController.RoomOption option,
                                    String entryText, String departureText) {
        if (option.tipo() == null || option.tipo().getPrecioPorNoche() == null) {
            return "—";
        }
        try {
            LocalDate entry = LocalDate.parse(entryText.trim(), DATE_FORMAT);
            LocalDate departure = LocalDate.parse(departureText.trim(), DATE_FORMAT);
            long nights = ChronoUnit.DAYS.between(entry, departure);
            if (nights <= 0) {
                return "—";
            }
            BigDecimal total = option.tipo().getPrecioPorNoche().multiply(BigDecimal.valueOf(nights));
            return formatCurrency(total);
        } catch (DateTimeParseException exception) {
            return "—";
        }
    }

    private String formatCurrency(BigDecimal amount) {
        return amount == null ? "—"
                : NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR")).format(amount);
    }

    private String estadoLabel(EstadoReserva estado) {
        return switch (estado) {
            case PENDIENTE -> "Pendiente";
            case CONFIRMADA -> "Confirmada";
            case EN_CURSO -> "En curso";
            case FINALIZADA -> "Finalizada";
            case CANCELADA -> "Cancelada";
        };
    }

    private void setLoading(boolean loading) {
        queryButton.setEnabled(!loading);
        clearButton.setEnabled(!loading);
        guestFilter.setEnabled(!loading);
        statusFilter.setEnabled(!loading);
        fromFilter.setEnabled(!loading);
        toFilter.setEnabled(!loading);
        newButton.setEnabled(!loading);
        detailButton.setEnabled(!loading);
        confirmButton.setEnabled(false);
        cancelButton.setEnabled(false);
        table.setEnabled(!loading);
        if (loading) {
            feedback.setText("Cargando o actualizando reservas…");
            feedback.setForeground(HotelTheme.MUTED_TEXT);
        } else {
            actualizarAcciones();
        }
    }

    private void mostrarError(String message) {
        feedback.setText(message);
        feedback.setForeground(HotelTheme.ERROR);
    }
}
