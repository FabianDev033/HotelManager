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

/** Check-in form card with fixed example values. */
public final class CheckInView extends JPanel {
    public CheckInView() {
        super(new BorderLayout(0, 18));
        HotelTheme.styleCard(this);

        JLabel heading = new JLabel("Check-in");
        heading.setFont(HotelTheme.bodyBoldFont().deriveFont(19f));
        heading.setForeground(HotelTheme.TEXT);
        add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        addField(fields, "Reserva", "R-0101");
        fields.add(Box.createRigidArea(new Dimension(0, 14)));
        addField(fields, "Huésped", "Laura Gómez");
        fields.add(Box.createRigidArea(new Dimension(0, 14)));
        addField(fields, "Habitación", "101");
        add(fields, BorderLayout.CENTER);

        JButton action = new JButton("Registrar ingreso");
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
