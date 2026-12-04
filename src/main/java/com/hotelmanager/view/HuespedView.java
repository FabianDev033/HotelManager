package com.hotelmanager.view;

import com.hotelmanager.controller.HuespedController;
import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Objects;

/** Guest directory with search, registration and editing actions. */
public final class HuespedView extends JPanel {
    private final HuespedController controller;
    private final JTextField searchField = new JTextField();
    private final JLabel feedback = new JLabel(" ");
    private final JButton searchButton = new JButton("Buscar");
    private final JButton newButton = new JButton("Nuevo");
    private final JButton editButton = new JButton("Modificar");
    private final JButton deleteButton = new JButton("Eliminar");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Apellido", "Documento", "Teléfono", "Email"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private List<Huesped> huespedes = List.of();

    public HuespedView(HuespedController controller) {
        super(new BorderLayout(0, 22));
        this.controller = Objects.requireNonNull(controller);
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        add(createTitle(), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(createSearchCard(), BorderLayout.NORTH);
        body.add(createGuestTableCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        searchButton.addActionListener(event -> mostrarFiltrados());
        searchField.addActionListener(event -> mostrarFiltrados());
        newButton.addActionListener(event -> abrirFormulario(null));
        editButton.addActionListener(event -> editarSeleccionado());
        deleteButton.addActionListener(event -> eliminarSeleccionado());
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                boolean selected = table.getSelectedRow() >= 0;
                editButton.setEnabled(selected);
                deleteButton.setEnabled(selected);
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editarSeleccionado();
                }
            }
        });
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private JPanel createSearchCard() {
        JPanel card = new JPanel(new BorderLayout(18, 8));
        HotelTheme.styleCard(card);

        JPanel search = new JPanel(new BorderLayout(0, 8));
        search.setOpaque(false);
        JLabel label = new JLabel("Buscar por nombre, documento o contacto");
        label.setFont(HotelTheme.bodyFont().deriveFont(16f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        search.add(label, BorderLayout.NORTH);
        HotelTheme.styleField(searchField);
        search.add(searchField, BorderLayout.CENTER);

        feedback.setFont(HotelTheme.bodyFont().deriveFont(13f));
        feedback.setForeground(HotelTheme.MUTED_TEXT);
        search.add(feedback, BorderLayout.SOUTH);
        card.add(search, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 20));
        actions.setOpaque(false);
        HotelTheme.stylePrimaryButton(searchButton);
        HotelTheme.stylePrimaryButton(newButton);
        HotelTheme.styleSecondaryButton(editButton);
        HotelTheme.styleSecondaryButton(deleteButton);
        for (JButton button : List.of(searchButton, newButton, editButton, deleteButton)) {
            button.setFont(HotelTheme.bodyFont().deriveFont(14f));
            button.setPreferredSize(new Dimension(button == editButton ? 116 : 94, 42));
            actions.add(button);
        }
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel createGuestTableCard() {
        JPanel card = new JPanel(new BorderLayout());
        HotelTheme.styleCard(card);

        HotelTheme.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.removeColumn(table.getColumnModel().getColumn(0));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JLabel createTitle() {
        JLabel title = new JLabel("Huéspedes");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        return title;
    }

    private void cargar() {
        setBusy(true);
        controller.cargar(loading -> setBusy(loading), loaded -> {
            huespedes = loaded;
            mostrarFiltrados();
            feedback.setText(loaded.size() + (loaded.size() == 1 ? " huésped" : " huéspedes"));
            feedback.setForeground(HotelTheme.MUTED_TEXT);
        }, this::mostrarError);
    }

    public void actualizar() {
        cargar();
    }

    private void mostrarFiltrados() {
        List<Huesped> filtrados = controller.filtrar(huespedes, searchField.getText());
        tableModel.setRowCount(0);
        for (Huesped huesped : filtrados) {
            tableModel.addRow(new Object[]{
                    huesped.getId(), huesped.getNombre(), huesped.getApellido(), huesped.getDocumento(),
                    valorOBlanco(huesped.getTelefono()), valorOBlanco(huesped.getEmail())});
        }
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
        if (filtrados.isEmpty() && !searchField.getText().isBlank()) {
            feedback.setText("No hay huéspedes que coincidan con la búsqueda.");
        }
    }

    private void editarSeleccionado() {
        Huesped seleccionado = obtenerSeleccionado();
        if (seleccionado == null) {
            mostrarError("Seleccioná un huésped para modificar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    private void eliminarSeleccionado() {
        Huesped seleccionado = obtenerSeleccionado();
        if (seleccionado == null) {
            mostrarError("Seleccioná un huésped para eliminar.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Eliminar a " + seleccionado.getNombre() + " " + seleccionado.getApellido() + "?\n"
                        + "Solo se puede eliminar si no tiene reservas asociadas.",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        controller.eliminar(seleccionado.getId(), loading -> setBusy(loading), eliminado -> {
            if (eliminado) {
                feedback.setText("Huésped eliminado correctamente.");
                feedback.setForeground(HotelTheme.SUCCESS_TEXT);
                cargar();
            } else {
                mostrarError("No se encontró el huésped; actualizá la lista e intentá de nuevo.");
            }
        }, this::mostrarError);
    }

    private Huesped obtenerSeleccionado() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(selectedRow);
        Object value = tableModel.getValueAt(modelRow, 0);
        if (!(value instanceof Number number)) {
            return null;
        }
        Long id = number.longValue();
        return huespedes.stream().filter(huesped -> id.equals(huesped.getId())).findFirst().orElse(null);
    }

    private void abrirFormulario(Huesped existente) {
        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                existente == null ? "Nuevo huésped" : "Modificar huésped",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout(0, 16));

        JTextField nombre = new JTextField(existente == null ? "" : existente.getNombre());
        JTextField apellido = new JTextField(existente == null ? "" : existente.getApellido());
        JTextField documento = new JTextField(existente == null ? "" : existente.getDocumento());
        JTextField telefono = new JTextField(existente == null ? "" : valor(existente.getTelefono()));
        JTextField email = new JTextField(existente == null ? "" : valor(existente.getEmail()));
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBorder(BorderFactory.createEmptyBorder(20, 24, 0, 24));
        addFormField(fields, "Nombre", nombre, 0);
        addFormField(fields, "Apellido", apellido, 1);
        addFormField(fields, "Documento", documento, 2);
        addFormField(fields, "Teléfono", telefono, 3);
        addFormField(fields, "Email", email, 4);
        dialog.add(fields, BorderLayout.CENTER);

        JLabel error = new JLabel(" ");
        error.setForeground(HotelTheme.ERROR);
        error.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        JButton save = new JButton("Guardar");
        JButton cancel = new JButton("Cancelar");
        HotelTheme.stylePrimaryButton(save);
        HotelTheme.styleSecondaryButton(cancel);
        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 24, 20, 24));
        footer.add(error, BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(save);
        footer.add(actions, BorderLayout.SOUTH);
        dialog.add(footer, BorderLayout.SOUTH);

        cancel.addActionListener(event -> dialog.dispose());
        save.addActionListener(event -> {
            Huesped huesped = new Huesped(
                    nombre.getText(), apellido.getText(), documento.getText(),
                    telefono.getText(), email.getText());
            if (existente != null) {
                huesped.setId(existente.getId());
            }
            controller.guardar(huesped, loading -> {
                save.setEnabled(!loading);
                cancel.setEnabled(!loading);
                error.setText(loading ? "Guardando…" : " ");
                if (loading) {
                    error.setForeground(HotelTheme.MUTED_TEXT);
                }
            }, saved -> {
                dialog.dispose();
                feedback.setText("Huésped guardado correctamente.");
                feedback.setForeground(HotelTheme.SUCCESS_TEXT);
                cargar();
            }, message -> {
                error.setText(message);
                error.setForeground(HotelTheme.ERROR);
            });
        });

        dialog.setMinimumSize(new Dimension(540, 440));
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addFormField(JPanel parent, String labelText, JTextField field, int row) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.weightx = 0;
        labelConstraints.fill = GridBagConstraints.HORIZONTAL;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(0, 0, 12, 14);
        JLabel label = new JLabel(labelText);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        parent.add(label, labelConstraints);

        HotelTheme.styleField(field);
        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(0, 0, 12, 0);
        parent.add(field, fieldConstraints);
    }

    private String valorOBlanco(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private String valor(String value) {
        return value == null ? "" : value;
    }

    private void setBusy(boolean busy) {
        searchButton.setEnabled(!busy);
        newButton.setEnabled(!busy);
        editButton.setEnabled(!busy && table.getSelectedRow() >= 0);
        deleteButton.setEnabled(!busy && table.getSelectedRow() >= 0);
        searchField.setEnabled(!busy);
        if (busy) {
            feedback.setText("Cargando huéspedes…");
            feedback.setForeground(HotelTheme.MUTED_TEXT);
        }
    }

    private void mostrarError(String message) {
        feedback.setText(message);
        feedback.setForeground(HotelTheme.ERROR);
    }
}
