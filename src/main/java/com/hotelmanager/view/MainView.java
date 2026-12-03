package com.hotelmanager.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

//main de prueba para ver que anda el proyecto

/** Ventana principal con navegación inicial para los módulos del hotel. */
public final class MainView extends JFrame {
    private static final Color NAV_COLOR = new Color(35, 48, 66);
    private static final Color ACCENT_COLOR = new Color(48, 105, 150);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    public MainView() {
        super("Hotel Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 580));
        setSize(1100, 700);
        setLocationRelativeTo(null);

        add(createNavigation(), BorderLayout.WEST);
        add(createContent(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel createNavigation() {
        JPanel navigation = new JPanel(new BorderLayout());
        navigation.setBackground(NAV_COLOR);
        navigation.setPreferredSize(new Dimension(220, 0));

        JLabel brand = new JLabel("HOTEL MANAGER", SwingConstants.CENTER);
        brand.setForeground(Color.WHITE);
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 18f));
        brand.setBorder(BorderFactory.createEmptyBorder(24, 12, 24, 12));
        navigation.add(brand, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 8));
        buttons.setOpaque(false);
        buttons.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        addNavigationButton(buttons, "Inicio", "Inicio");
        addNavigationButton(buttons, "Huéspedes", "Huéspedes");
        addNavigationButton(buttons, "Habitaciones", "Habitaciones");
        addNavigationButton(buttons, "Reservas", "Reservas");
        addNavigationButton(buttons, "Pagos", "Pagos");
        addNavigationButton(buttons, "Reportes", "Reportes");
        navigation.add(buttons, BorderLayout.CENTER);

        return navigation;
    }

    private void addNavigationButton(JPanel buttons, String label, String cardName) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setBackground(NAV_COLOR);
        button.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        button.addActionListener(event -> cardLayout.show(content, cardName));
        buttons.add(button);
    }

    private JPanel createContent() {
        content.setBackground(new Color(245, 247, 250));
        content.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        content.add(createWelcomePanel(), "Inicio");
        content.add(createPlaceholderPanel("Huéspedes"), "Huéspedes");
        content.add(createPlaceholderPanel("Habitaciones"), "Habitaciones");
        content.add(createPlaceholderPanel("Reservas"), "Reservas");
        content.add(createPlaceholderPanel("Pagos"), "Pagos");
        content.add(createPlaceholderPanel("Reportes"), "Reportes");
        return content;
    }

    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Bienvenido a Hotel Manager");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        title.setForeground(NAV_COLOR);
        panel.add(title, BorderLayout.NORTH);

        JLabel description = new JLabel("Seleccioná un módulo del menú para comenzar.");
        description.setFont(description.getFont().deriveFont(16f));
        description.setForeground(new Color(90, 100, 112));
        description.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        panel.add(description, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPlaceholderPanel(String moduleName) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel(moduleName);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        title.setForeground(NAV_COLOR);
        panel.add(title, BorderLayout.NORTH);

        JLabel description = new JLabel("El módulo de " + moduleName.toLowerCase()
                + " estará disponible en una próxima etapa.");
        description.setFont(description.getFont().deriveFont(16f));
        description.setForeground(new Color(90, 100, 112));
        description.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        panel.add(description, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        statusBar.setBackground(ACCENT_COLOR);

        JLabel status = new JLabel("Sistema listo");
        status.setForeground(Color.WHITE);
        statusBar.add(status, BorderLayout.WEST);
        return statusBar;
    }
}
