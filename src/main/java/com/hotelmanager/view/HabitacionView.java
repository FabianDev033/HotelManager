package com.hotelmanager.view;

import com.hotelmanager.controller.HabitacionController;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.view.components.StatusCellRenderer;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Room directory with search, filters and create/edit form. */
public final class HabitacionView extends JPanel {
    private final HabitacionController controller;
    private final JTextField searchField = new JTextField();
    private final JComboBox<TypeFilter> typeFilter = new JComboBox<>();
    private final JComboBox<EstadoHabitacion> stateFilter = new JComboBox<>();
    private final JLabel feedback = new JLabel(" ");
    private final JLabel formHeading = new JLabel("Habitación");
    private final JLabel typeDetails = new JLabel(" ");
    private final JTextField numberField = new JTextField();
    private final JTextField floorField = new JTextField();
    private final JComboBox<TipoHabitacion> typeField = new JComboBox<>();
    private final JComboBox<EstadoHabitacion> stateField = new JComboBox<>(EstadoHabitacion.values());
    private final JButton saveButton = new JButton("Guardar");
    private final JButton newButton = new JButton("Nueva");
    private final JButton deleteButton = new JButton("Eliminar");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nº", "Piso", "Tipo", "Cap.", "Precio / noche", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private List<HabitacionController.RoomRow> rooms = List.of();
    private List<TipoHabitacion> types = List.of();
    private Habitacion selectedRoom;

    public HabitacionView(HabitacionController controller) {
        super(new BorderLayout(0, 22));
        this.controller = Objects.requireNonNull(controller);
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));
        add(createTitle(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);

        HotelTheme.styleField(searchField);
        styleTypeFilter();
        styleStateCombobox(stateFilter, true);
        styleTypeCombobox(typeField);
        styleStateCombobox(stateField, false);
        HotelTheme.stylePrimaryButton(saveButton);
        HotelTheme.styleSecondaryButton(newButton);
        HotelTheme.styleSecondaryButton(deleteButton);
        deleteButton.setEnabled(false);
        deleteButton.setToolTipText("El backend no ofrece baja de habitaciones; se conserva el historial.");

        searchField.addActionListener(event -> mostrarFiltradas());
        typeFilter.addActionListener(event -> mostrarFiltradas());
        stateFilter.addActionListener(event -> mostrarFiltradas());
        saveButton.addActionListener(event -> guardar());
        newButton.addActionListener(event -> limpiarFormulario());
        typeField.addActionListener(event -> actualizarDetalleTipo());
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                seleccionarHabitacion();
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2) {
                    seleccionarHabitacion();
                }
            }
        });
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = 0;
        left.weightx = 0.59;
        left.weighty = 1;
        left.fill = GridBagConstraints.BOTH;
        left.insets = new Insets(0, 0, 0, 10);
        body.add(createRoomsCard(), left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = 0;
        right.weightx = 0.41;
        right.weighty = 1;
        right.fill = GridBagConstraints.BOTH;
        right.insets = new Insets(0, 10, 0, 0);
        body.add(createRoomFormCard(), right);
        return body;
    }

    private JPanel createRoomsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        HotelTheme.styleCard(card);

        JPanel filters = new JPanel(new GridLayout(3, 1, 0, 9));
        filters.setOpaque(false);
        filters.add(createFilter("Buscar por número o tipo", searchField));
        filters.add(createFilter("Tipo", typeFilter));
        filters.add(createFilter("Estado", stateFilter));
        card.add(filters, BorderLayout.NORTH);

        HotelTheme.styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                Component cell = super.getTableCellRendererComponent(
                        source, value, selected, focused, row, column);
                boolean keepSelected = selected || esHabitacionSeleccionada(row);
                cell.setBackground(keepSelected ? HotelTheme.ROOM_SELECTED : HotelTheme.SURFACE);
                cell.setForeground(HotelTheme.TEXT);
                return cell;
            }
        });
        StatusCellRenderer statusRenderer = new StatusCellRenderer();
        table.getColumnModel().getColumn(6).setCellRenderer((source, value, selected, focused, row, column) ->
                statusRenderer.getTableCellRendererComponent(
                        source, value, selected || esHabitacionSeleccionada(row), focused, row, column));
        table.removeColumn(table.getColumnModel().getColumn(0));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scroll, BorderLayout.CENTER);

        feedback.setForeground(HotelTheme.MUTED_TEXT);
        feedback.setFont(HotelTheme.bodyFont().deriveFont(15f));
        feedback.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        card.add(feedback, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createFilter(String labelText, Component field) {
        JPanel group = new JPanel(new BorderLayout(0, 6));
        group.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(HotelTheme.bodyFont().deriveFont(14f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private JPanel createRoomFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        HotelTheme.styleCard(card);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        formHeading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        formHeading.setForeground(HotelTheme.TEXT);
        formHeading.setAlignmentX(LEFT_ALIGNMENT);
        fields.add(formHeading);
        fields.add(Box.createRigidArea(new Dimension(0, 18)));
        addFormField(fields, "Número", numberField);
        addFormField(fields, "Piso", floorField);
        addFormField(fields, "Tipo", typeField);
        typeDetails.setFont(HotelTheme.bodyFont().deriveFont(13f));
        typeDetails.setForeground(HotelTheme.MUTED_TEXT);
        typeDetails.setAlignmentX(LEFT_ALIGNMENT);
        fields.add(typeDetails);
        fields.add(Box.createRigidArea(new Dimension(0, 14)));
        addFormField(fields, "Estado", stateField);
        card.add(fields, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 3, 8, 0));
        actions.setOpaque(false);
        actions.add(saveButton);
        actions.add(newButton);
        actions.add(deleteButton);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void addFormField(JPanel parent, String labelText, Component field) {
        JLabel label = new JLabel(labelText);
        label.setFont(HotelTheme.bodyFont().deriveFont(15f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(label);
        parent.add(Box.createRigidArea(new Dimension(0, 6)));
        if (field instanceof JTextField textField) {
            HotelTheme.styleField(textField);
            textField.setMaximumSize(new Dimension(Integer.MAX_VALUE, HotelTheme.CONTROL_HEIGHT));
        }
        if (field instanceof JComboBox<?> comboBox) {
            comboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, HotelTheme.CONTROL_HEIGHT));
        }
        if (field instanceof JComponent component) {
            component.setAlignmentX(LEFT_ALIGNMENT);
        }
        parent.add(field);
        parent.add(Box.createRigidArea(new Dimension(0, 14)));
    }

    private void styleTypeFilter() {
        typeFilter.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value == null ? "Todos" : value.toString());
                return this;
            }
        });
        HotelTheme.styleComboBox(typeFilter);
    }

    private void styleTypeCombobox(JComboBox<TipoHabitacion> comboBox) {
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof TipoHabitacion tipo ? tipo.getNombre() : "Seleccioná un tipo");
                return this;
            }
        });
        HotelTheme.styleComboBox(comboBox);
    }

    private void styleStateCombobox(JComboBox<EstadoHabitacion> comboBox, boolean includeAll) {
        comboBox.removeAllItems();
        if (includeAll) {
            comboBox.addItem(null);
        }
        for (EstadoHabitacion estado : EstadoHabitacion.values()) {
            comboBox.addItem(estado);
        }
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof EstadoHabitacion estado
                        ? estadoLabel(estado) : includeAll ? "Todos" : "Seleccioná un estado");
                return this;
            }
        });
        HotelTheme.styleComboBox(comboBox);
    }

    private JLabel createTitle() {
        JLabel title = new JLabel("Habitaciones");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        return title;
    }

    private void cargar() {
        setLoading(true);
        controller.cargar(this::setLoading, snapshot -> {
            rooms = snapshot.habitaciones();
            types = snapshot.tipos();
            recargarCombosDeTipo();
            mostrarFiltradas();
            mostrarMensaje(rooms.size() + (rooms.size() == 1 ? " habitación" : " habitaciones"),
                    HotelTheme.MUTED_TEXT);
        }, this::mostrarError);
    }

    public void actualizar() {
        cargar();
    }

    private void recargarCombosDeTipo() {
        TypeFilter oldFilter = (TypeFilter) typeFilter.getSelectedItem();
        typeFilter.removeAllItems();
        typeFilter.addItem(new TypeFilter(null, "Todos"));
        for (TipoHabitacion tipo : types) {
            typeFilter.addItem(new TypeFilter(tipo.getId(), tipo.getNombre()));
        }
        if (oldFilter != null && oldFilter.id() != null) {
            for (int i = 0; i < typeFilter.getItemCount(); i++) {
                if (oldFilter.id().equals(typeFilter.getItemAt(i).id())) {
                    typeFilter.setSelectedIndex(i);
                    break;
                }
            }
        }

        Long selectedTypeId = selectedRoom == null ? null : selectedRoom.getTipoId();
        typeField.removeAllItems();
        for (TipoHabitacion tipo : types) {
            typeField.addItem(tipo);
            if (selectedTypeId != null && selectedTypeId.equals(tipo.getId())) {
                typeField.setSelectedItem(tipo);
            }
        }
        actualizarDetalleTipo();
    }

    private void mostrarFiltradas() {
        TypeFilter selectedType = (TypeFilter) typeFilter.getSelectedItem();
        EstadoHabitacion state = (EstadoHabitacion) stateFilter.getSelectedItem();
        List<HabitacionController.RoomRow> filtered = controller.filtrar(
                rooms, searchField.getText(), selectedType == null ? null : selectedType.id(), state);
        tableModel.setRowCount(0);
        if (filtered.isEmpty()) {
            tableModel.addRow(new Object[]{null, "No hay habitaciones", "", "", "", "", ""});
        } else {
            for (HabitacionController.RoomRow row : filtered) {
                Habitacion room = row.habitacion();
                TipoHabitacion type = row.tipo();
                tableModel.addRow(new Object[]{room.getId(), room.getNumero(), room.getPiso(), row.tipoNombre(),
                        type == null ? "—" : type.getCapacidad(),
                        type == null ? "—" : formatPrice(type), estadoLabel(room.getEstado())});
            }
        }
    }

    private void seleccionarHabitacion() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(selectedRow);
        Object value = tableModel.getValueAt(modelRow, 0);
        if (!(value instanceof Number number)) {
            return;
        }
        Long id = number.longValue();
        rooms.stream().map(HabitacionController.RoomRow::habitacion)
                .filter(room -> id.equals(room.getId())).findFirst()
                .ifPresent(room -> {
                    selectedRoom = room;
                    formHeading.setText("Modificar habitación " + room.getNumero());
                    numberField.setText(String.valueOf(room.getNumero()));
                    floorField.setText(String.valueOf(room.getPiso()));
                    stateField.setSelectedItem(room.getEstado());
                    recargarCombosDeTipo();
                    table.repaint();
                });
    }

    private boolean esHabitacionSeleccionada(int viewRow) {
        if (selectedRoom == null || selectedRoom.getId() == null || viewRow < 0
                || viewRow >= table.getRowCount()) {
            return false;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        Object value = tableModel.getValueAt(modelRow, 0);
        return value instanceof Number number && selectedRoom.getId().equals(number.longValue());
    }

    private void guardar() {
        try {
            Integer number = Integer.valueOf(numberField.getText().trim());
            Integer floor = Integer.valueOf(floorField.getText().trim());
            TipoHabitacion selectedType = (TipoHabitacion) typeField.getSelectedItem();
            if (selectedType == null) {
                mostrarError("Seleccioná un tipo de habitación.");
                return;
            }
            Habitacion room = new Habitacion(number, floor, selectedType.getId(),
                    (EstadoHabitacion) stateField.getSelectedItem());
            if (selectedRoom != null) {
                room.setId(selectedRoom.getId());
            }
            controller.guardar(room, this::setLoading, saved -> {
                mostrarMensaje("Habitación guardada correctamente.", HotelTheme.SUCCESS_TEXT);
                limpiarFormulario();
                cargar();
            }, this::mostrarError);
        } catch (NumberFormatException exception) {
            mostrarError("Número y piso deben ser valores numéricos enteros.");
        }
    }

    private void limpiarFormulario() {
        table.clearSelection();
        selectedRoom = null;
        table.repaint();
        formHeading.setText("Nueva habitación");
        numberField.setText("");
        floorField.setText("");
        if (typeField.getItemCount() > 0) {
            typeField.setSelectedIndex(0);
        }
        stateField.setSelectedItem(EstadoHabitacion.DISPONIBLE);
        actualizarDetalleTipo();
        mostrarMensaje(" ", HotelTheme.MUTED_TEXT);
    }

    private void actualizarDetalleTipo() {
        TipoHabitacion selected = (TipoHabitacion) typeField.getSelectedItem();
        if (selected == null) {
            typeDetails.setText(types.isEmpty() ? "No hay tipos de habitación cargados." : " ");
        } else {
            typeDetails.setText("Capacidad " + selected.getCapacidad() + " · " + formatPrice(selected) + " por noche");
        }
    }

    private String formatPrice(TipoHabitacion tipo) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR"))
                .format(tipo.getPrecioPorNoche());
    }

    private String estadoLabel(EstadoHabitacion estado) {
        if (estado == null) {
            return "—";
        }
        return switch (estado) {
            case DISPONIBLE -> "Disponible";
            case OCUPADA -> "Ocupada";
            case MANTENIMIENTO -> "Mantenimiento";
            case LIMPIEZA -> "Limpieza";
        };
    }

    private void setLoading(boolean loading) {
        searchField.setEnabled(!loading);
        typeFilter.setEnabled(!loading);
        stateFilter.setEnabled(!loading);
        saveButton.setEnabled(!loading);
        newButton.setEnabled(!loading);
        typeField.setEnabled(!loading);
        stateField.setEnabled(!loading);
        numberField.setEnabled(!loading);
        floorField.setEnabled(!loading);
        if (loading) {
            mostrarMensaje("Cargando o guardando habitaciones…", HotelTheme.MUTED_TEXT);
        }
    }

    private void mostrarMensaje(String message, java.awt.Color color) {
        feedback.setText(message);
        feedback.setForeground(color);
        feedback.setFont(HotelTheme.bodyFont().deriveFont(15f));
        feedback.setOpaque(false);
        feedback.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    private void mostrarError(String message) {
        feedback.setText(message);
        feedback.setForeground(HotelTheme.ERROR);
        feedback.setFont(HotelTheme.bodyBoldFont().deriveFont(16f));
        feedback.setOpaque(true);
        feedback.setBackground(new java.awt.Color(255, 238, 238));
        feedback.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(241, 194, 194)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    private record TypeFilter(Long id, String name) {
        @Override
        public String toString() {
            return name;
        }
    }
}
