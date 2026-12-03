package com.hotelmanager.view;

import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/** Payment entry form and example account summary. */
public final class PagoView extends JPanel {
    public PagoView() {
        super(new BorderLayout(0, 22));
        setBackground(HotelTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        JLabel title = new JLabel("Pagos");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        JPanel topCards = new JPanel(new GridLayout(1, 2, 20, 0));
        topCards.setOpaque(false);
        topCards.add(createPaymentFormCard());
        topCards.add(createAccountCard());
        topCards.setPreferredSize(new Dimension(800, 320));
        body.add(topCards, BorderLayout.NORTH);
        body.add(createPaymentsTableCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel createPaymentFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        HotelTheme.styleCard(card);

        JLabel heading = new JLabel("Registrar pago");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        addField(fields, "Reserva", "R-0102");
        fields.add(Box.createRigidArea(new Dimension(0, 14)));
        addField(fields, "Monto", "100000");
        fields.add(Box.createRigidArea(new Dimension(0, 14)));
        addField(fields, "Medio de pago", "Efectivo");
        card.add(fields, BorderLayout.CENTER);

        JButton action = new JButton("Registrar pago");
        HotelTheme.stylePrimaryButton(action);
        action.setFont(HotelTheme.bodyFont().deriveFont(16f));
        action.setPreferredSize(new Dimension(400, 50));
        card.add(action, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createAccountCard() {
        JPanel card = new JPanel(new BorderLayout(0, 20));
        HotelTheme.styleCard(card);

        JLabel heading = new JLabel("Estado de cuenta");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        addSummaryRow(rows, "Estadía (3 noches)", "$ 204.000", false);
        addSummaryRow(rows, "Pagado", "$ 100.000", false);
        addSummaryRow(rows, "Saldo pendiente", "$ 104.000", false);
        addSummaryRow(rows, "Importe final", "$ 204.000", true);
        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    private void addSummaryRow(JPanel parent, String labelText, String amountText, boolean emphasized) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        Font font = HotelTheme.bodyFont().deriveFont(emphasized ? Font.BOLD : Font.PLAIN, 17f);

        JLabel label = new JLabel(labelText);
        label.setFont(font);
        label.setForeground(HotelTheme.TEXT);
        row.add(label, BorderLayout.WEST);

        JLabel amount = new JLabel(amountText);
        amount.setFont(font);
        amount.setForeground(HotelTheme.TEXT);
        row.add(amount, BorderLayout.EAST);

        parent.add(row);
        if (!emphasized) {
            JPanel divider = new JPanel();
            divider.setBackground(HotelTheme.BORDER);
            divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            divider.setPreferredSize(new Dimension(200, 1));
            parent.add(divider);
        }
    }

    private JPanel createPaymentsTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        HotelTheme.styleCard(card);

        JLabel heading = new JLabel("Pagos de la reserva");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        card.add(heading, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{{"02/12/2026", "Efectivo", "$ 100.000"}},
                new Object[]{"Fecha", "Medio", "Monto"}) {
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

    private void addField(JPanel parent, String labelText, String value) {
        JLabel label = new JLabel(labelText);
        label.setFont(HotelTheme.bodyFont().deriveFont(16f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        parent.add(label);
        parent.add(Box.createRigidArea(new Dimension(0, 7)));

        JTextField field = new JTextField(value);
        HotelTheme.styleField(field);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, HotelTheme.CONTROL_HEIGHT));
        parent.add(field);
    }
}
