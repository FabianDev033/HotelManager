package com.hotelmanager.view;

import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Static sign-in screen; continuing only opens the visual hotel dashboard. */
public final class LoginView extends JPanel {
    public LoginView(Runnable onContinue) {
        super(new GridBagLayout());
        setBackground(HotelTheme.BACKGROUND);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(HotelTheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HotelTheme.BORDER),
                BorderFactory.createEmptyBorder(40, 48, 40, 48)));
        card.setPreferredSize(new Dimension(600, 510));

        JLabel title = new JLabel("Hotel Manager");
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        card.add(title);

        card.add(Box.createRigidArea(new Dimension(0, 14)));
        JLabel subtitle = new JLabel("Ingresá con tu usuario para continuar");
        subtitle.setFont(HotelTheme.bodyFont().deriveFont(17f));
        subtitle.setForeground(HotelTheme.MUTED_TEXT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createRigidArea(new Dimension(0, 30)));

        JTextField username = new JTextField("admin");
        HotelTheme.styleField(username);
        username.setMaximumSize(new Dimension(Integer.MAX_VALUE, HotelTheme.CONTROL_HEIGHT));
        addField(card, "Usuario", username);

        card.add(Box.createRigidArea(new Dimension(0, 20)));
        JPasswordField password = new JPasswordField("hotel123");
        HotelTheme.styleField(password);
        password.setMaximumSize(new Dimension(Integer.MAX_VALUE, HotelTheme.CONTROL_HEIGHT));
        addField(card, "Contraseña", password);

        card.add(Box.createRigidArea(new Dimension(0, 26)));
        JButton enter = new JButton("Ingresar");
        HotelTheme.stylePrimaryButton(enter);
        enter.setFont(HotelTheme.bodyFont().deriveFont(17f));
        enter.setAlignmentX(LEFT_ALIGNMENT);
        enter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        enter.setPreferredSize(new Dimension(500, 52));
        enter.addActionListener(event -> onContinue.run());
        card.add(enter);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.insets = new Insets(24, 24, 24, 24);
        add(card, constraints);
    }

    private void addField(JPanel card, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(HotelTheme.bodyFont().deriveFont(16f));
        label.setForeground(HotelTheme.MUTED_TEXT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        card.add(label);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(field);
    }
}
