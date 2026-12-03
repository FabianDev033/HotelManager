package com.hotelmanager.view;

import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Reports screen with a fixed example of weekly revenue. */
public final class ReporteView extends JPanel {
    public ReporteView() {
        super(new BorderLayout(0, 22));
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        JLabel title = new JLabel("Reportes");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(createFilters(), BorderLayout.NORTH);
        body.add(createResultsCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel createFilters() {
        JPanel filters = new JPanel(new GridBagLayout());
        HotelTheme.styleCard(filters);

        JComboBox<String> report = new JComboBox<>(new String[]{"Ingresos", "Ocupación", "Reservas"});
        HotelTheme.styleComboBox(report);
        addFilter(filters, "Reporte", report, 0, 0.24);

        JTextField from = new JTextField("01/11/2026");
        HotelTheme.styleField(from);
        addFilter(filters, "Desde", from, 1, 0.26);

        JTextField to = new JTextField("30/11/2026");
        HotelTheme.styleField(to);
        addFilter(filters, "Hasta", to, 2, 0.26);

        JButton generate = new JButton("Generar");
        HotelTheme.stylePrimaryButton(generate);
        generate.setPreferredSize(new Dimension(140, HotelTheme.CONTROL_HEIGHT));
        GridBagConstraints generateConstraints = new GridBagConstraints();
        generateConstraints.gridx = 3;
        generateConstraints.gridy = 0;
        generateConstraints.weightx = 0.13;
        generateConstraints.fill = GridBagConstraints.HORIZONTAL;
        generateConstraints.anchor = GridBagConstraints.SOUTH;
        generateConstraints.insets = new Insets(22, 10, 0, 0);
        filters.add(generate, generateConstraints);

        JButton export = new JButton("Exportar");
        HotelTheme.styleSecondaryButton(export);
        export.setPreferredSize(new Dimension(140, HotelTheme.CONTROL_HEIGHT));
        GridBagConstraints exportConstraints = new GridBagConstraints();
        exportConstraints.gridx = 4;
        exportConstraints.gridy = 0;
        exportConstraints.weightx = 0.13;
        exportConstraints.fill = GridBagConstraints.HORIZONTAL;
        exportConstraints.anchor = GridBagConstraints.SOUTH;
        exportConstraints.insets = new Insets(22, 10, 0, 0);
        filters.add(export, exportConstraints);
        return filters;
    }

    private void addFilter(JPanel parent, String labelText, java.awt.Component field, int column, double weight) {
        JPanel group = new JPanel(new BorderLayout(0, 8));
        group.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(HotelTheme.bodyFont().deriveFont(16f));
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
        JPanel card = new JPanel(new BorderLayout(0, 18));
        HotelTheme.styleCard(card);

        JLabel heading = new JLabel("Ingresos por período");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{
                        {"01/11 – 07/11", "12", "$ 980.000"},
                        {"08/11 – 14/11", "15", "$ 1.150.000"},
                        {"15/11 – 21/11", "14", "$ 1.040.000"},
                        {"22/11 – 30/11", "17", "$ 1.080.000"}
                },
                new Object[]{"Semana", "Reservas", "Ingresos"}) {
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

        JPanel total = new JPanel(new BorderLayout());
        total.setOpaque(false);
        total.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JLabel totalLabel = new JLabel("Total");
        totalLabel.setFont(HotelTheme.bodyBoldFont().deriveFont(18f));
        totalLabel.setForeground(HotelTheme.TEXT);
        total.add(totalLabel, BorderLayout.WEST);
        JLabel amount = new JLabel("$ 4.250.000");
        amount.setFont(HotelTheme.bodyBoldFont().deriveFont(18f));
        amount.setForeground(HotelTheme.TEXT);
        total.add(amount, BorderLayout.EAST);
        card.add(total, BorderLayout.SOUTH);
        return card;
    }
}
