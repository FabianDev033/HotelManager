package com.hotelmanager.view;

import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;

/** Check-out form card with fixed example values. */
public final class CheckOutView extends JPanel {
    public CheckOutView() {
        super(new BorderLayout(0, 18));
        HotelTheme.styleCard(this);

        JLabel heading = new JLabel("Check-out");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        addField(fields, "Habitación", "102");
        fields.add(Box.createRigidArea(new Dimension(0, 14)));
        addField(fields, "Huésped", "Julián Soto");
        fields.add(Box.createRigidArea(new Dimension(0, 14)));
        addField(fields, "Saldo pendiente", "$ 0");
        add(fields, BorderLayout.CENTER);

        JButton action = new JButton("Registrar salida");
        HotelTheme.stylePrimaryButton(action);
        action.setFont(HotelTheme.bodyFont().deriveFont(16f));
        action.setPreferredSize(new Dimension(400, 50));
        add(action, BorderLayout.SOUTH);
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
