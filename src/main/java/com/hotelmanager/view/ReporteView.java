package com.hotelmanager.view;

import com.hotelmanager.controller.ReporteController;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

/** Report filters, live results and CSV export. */
public final class ReporteView extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final ZoneId HOTEL_ZONE = ZoneId.of("America/Argentina/Buenos_Aires");

    private final ReporteController controller;
    private final JComboBox<ReporteController.ReportType> reportField = new JComboBox<>(
            ReporteController.ReportType.values());
    private final JTextField fromField;
    private final JTextField toField;
    private final JButton generateButton = new JButton("Generar");
    private final JButton exportButton = new JButton("Exportar CSV");
    private final JLabel feedback = new JLabel(" ");
    private final JLabel resultHeading = new JLabel("Generá un reporte para ver los resultados.");
    private final JLabel totalLabel = new JLabel(" ");
    private final JLabel totalValue = new JLabel(" ");
    private final DefaultTableModel resultsModel = new DefaultTableModel(new Object[0], 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable resultsTable = new JTable(resultsModel);
    private ReporteController.ReportData currentReport;

    public ReporteView(ReporteController controller) {
        super(new BorderLayout(0, 22));
        this.controller = Objects.requireNonNull(controller);
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        LocalDate today = LocalDate.now(HOTEL_ZONE);
        fromField = new JTextField(DATE_FORMAT.format(today.withDayOfMonth(1)));
        toField = new JTextField(DATE_FORMAT.format(today));

        JLabel title = new JLabel("Reportes");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(createFilters(), BorderLayout.NORTH);
        body.add(createResultsCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        reportField.addActionListener(event -> actualizarFechasHabilitadas());
        generateButton.addActionListener(event -> generarReporte());
        exportButton.addActionListener(event -> exportarReporte());
        fromField.addActionListener(event -> generarReporte());
        toField.addActionListener(event -> generarReporte());
        exportButton.setEnabled(false);
        actualizarFechasHabilitadas();
    }

    private JPanel createFilters() {
        JPanel filters = new JPanel(new GridBagLayout());
        HotelTheme.styleCard(filters);

        HotelTheme.styleComboBox(reportField);
        addFilter(filters, "Reporte", reportField, 0, 0.25);
        HotelTheme.styleField(fromField);
        addFilter(filters, "Desde (dd/mm/aaaa)", fromField, 1, 0.22);
        HotelTheme.styleField(toField);
        addFilter(filters, "Hasta (dd/mm/aaaa)", toField, 2, 0.22);

        JPanel actions = new JPanel(new BorderLayout(8, 8));
        actions.setOpaque(false);
        HotelTheme.stylePrimaryButton(generateButton);
        HotelTheme.styleSecondaryButton(exportButton);
        actions.add(generateButton, BorderLayout.NORTH);
        actions.add(exportButton, BorderLayout.CENTER);
        GridBagConstraints buttonConstraints = new GridBagConstraints();
        buttonConstraints.gridx = 3;
        buttonConstraints.gridy = 0;
        buttonConstraints.weightx = 0.22;
        buttonConstraints.fill = GridBagConstraints.HORIZONTAL;
        buttonConstraints.insets = new Insets(18, 10, 0, 0);
        filters.add(actions, buttonConstraints);

        feedback.setFont(HotelTheme.bodyFont().deriveFont(13f));
        feedback.setForeground(HotelTheme.MUTED_TEXT);
        GridBagConstraints feedbackConstraints = new GridBagConstraints();
        feedbackConstraints.gridx = 0;
        feedbackConstraints.gridy = 1;
        feedbackConstraints.gridwidth = 4;
        feedbackConstraints.weightx = 1;
        feedbackConstraints.fill = GridBagConstraints.HORIZONTAL;
        feedbackConstraints.insets = new Insets(8, 0, 0, 0);
        filters.add(feedback, feedbackConstraints);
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

    private JPanel createResultsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        HotelTheme.styleCard(card);

        resultHeading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        resultHeading.setForeground(HotelTheme.TEXT);
        card.add(resultHeading, BorderLayout.NORTH);

        HotelTheme.styleTable(resultsTable);
        JScrollPane scroll = new JScrollPane(resultsTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(HotelTheme.SURFACE);
        card.add(scroll, BorderLayout.CENTER);

        JPanel total = new JPanel(new BorderLayout(12, 0));
        total.setOpaque(false);
        total.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        totalLabel.setFont(HotelTheme.bodyBoldFont().deriveFont(17f));
        totalLabel.setForeground(HotelTheme.TEXT);
        totalValue.setFont(HotelTheme.bodyBoldFont().deriveFont(17f));
        totalValue.setForeground(HotelTheme.TEXT);
        total.add(totalLabel, BorderLayout.WEST);
        total.add(totalValue, BorderLayout.EAST);
        card.add(total, BorderLayout.SOUTH);
        return card;
    }

    public void actualizar() {
        generarReporte();
    }

    private void generarReporte() {
        ReporteController.ReportType type = (ReporteController.ReportType) reportField.getSelectedItem();
        if (type == null) {
            mostrarError("Seleccioná un tipo de reporte.");
            return;
        }
        LocalDate from = null;
        LocalDate to = null;
        if (type != ReporteController.ReportType.OCUPACION) {
            try {
                from = LocalDate.parse(fromField.getText().trim(), DATE_FORMAT);
                to = LocalDate.parse(toField.getText().trim(), DATE_FORMAT);
            } catch (DateTimeParseException exception) {
                mostrarError("Ingresá las fechas con formato dd/mm/aaaa.");
                return;
            }
        }

        currentReport = null;
        exportButton.setEnabled(false);
        controller.generar(type, from, to, this::setLoading, data -> {
            currentReport = data;
            mostrarDatos(data);
            feedback.setText("Reporte generado.");
            feedback.setForeground(HotelTheme.SUCCESS_TEXT);
            exportButton.setEnabled(true);
        }, this::mostrarError);
    }

    private void mostrarDatos(ReporteController.ReportData data) {
        resultHeading.setText(data.titulo() + " · " + data.periodo());
        resultsModel.setColumnIdentifiers(data.encabezados());
        resultsModel.setRowCount(0);
        if (data.filas().isEmpty()) {
            resultsModel.addRow(new Object[]{"No hay datos para este reporte"});
        } else {
            data.filas().forEach(row -> resultsModel.addRow(row.toArray()));
        }
        totalLabel.setText(data.totalLabel());
        totalValue.setText(data.totalValue());
    }

    private void exportarReporte() {
        if (currentReport == null) {
            mostrarError("Primero generá un reporte.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Exportar reporte como CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo CSV (*.csv)", "csv"));
        chooser.setSelectedFile(new java.io.File("reporte-"
                + currentReport.tipo().name().toLowerCase(java.util.Locale.ROOT) + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path destination = chooser.getSelectedFile().toPath();
        String filename = destination.getFileName().toString();
        if (!filename.toLowerCase(java.util.Locale.ROOT).endsWith(".csv")) {
            destination = destination.resolveSibling(filename + ".csv");
        }
        if (java.nio.file.Files.exists(destination)) {
            int overwrite = JOptionPane.showConfirmDialog(this,
                    "El archivo ya existe. ¿Querés reemplazarlo?", "Confirmar exportación",
                    JOptionPane.YES_NO_OPTION);
            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }
        controller.exportarCsv(currentReport, destination, this::setLoading, saved -> {
            feedback.setText("Reporte exportado: " + saved.getFileName());
            feedback.setForeground(HotelTheme.SUCCESS_TEXT);
        }, this::mostrarError);
    }

    private void actualizarFechasHabilitadas() {
        boolean dateRangeRequired = reportField.getSelectedItem() != ReporteController.ReportType.OCUPACION;
        fromField.setEnabled(dateRangeRequired);
        toField.setEnabled(dateRangeRequired);
    }

    private void setLoading(boolean loading) {
        reportField.setEnabled(!loading);
        fromField.setEnabled(!loading
                && reportField.getSelectedItem() != ReporteController.ReportType.OCUPACION);
        toField.setEnabled(!loading
                && reportField.getSelectedItem() != ReporteController.ReportType.OCUPACION);
        generateButton.setEnabled(!loading);
        exportButton.setEnabled(!loading && currentReport != null);
        if (loading) {
            feedback.setText("Procesando reporte…");
            feedback.setForeground(HotelTheme.MUTED_TEXT);
        }
    }

    private void mostrarError(String message) {
        feedback.setText(message);
        feedback.setForeground(HotelTheme.ERROR);
    }
}
