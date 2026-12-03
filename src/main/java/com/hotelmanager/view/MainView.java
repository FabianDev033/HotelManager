package com.hotelmanager.view;

import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Main application window with shared navigation and module cards. */
public final class MainView extends JFrame {
    private static final String[][] SECTIONS = {
            {"Dashboard", "Dashboard"},
            {"Habitaciones", "Habitaciones"},
            {"Huéspedes", "Huéspedes"},
            {"Reservas", "Reservas"},
            {"Check-in / Check-out", "Check-in / Check-out"},
            {"Pagos", "Pagos"},
            {"Reportes", "Reportes"}
    };

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final CardLayout rootLayout = new CardLayout();
    private final JPanel root = new JPanel(rootLayout);
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();

    public MainView() {
        super("Hotel Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setSize(1440, 900);
        setLocationRelativeTo(null);

        content.setBackground(HotelTheme.BACKGROUND);
        for (String[] section : SECTIONS) {
            JPanel page = createSectionView(section[1]);
            content.add(page, section[1]);
        }

        JPanel hotelApp = new JPanel(new BorderLayout());
        hotelApp.add(createSidebar(), BorderLayout.WEST);
        hotelApp.add(content, BorderLayout.CENTER);

        root.add(new LoginView(this::showHotelApp), "Login");
        root.add(hotelApp, "HotelApp");
        add(root, BorderLayout.CENTER);
        showSection("Dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(HotelTheme.SURFACE);
        sidebar.setPreferredSize(new Dimension(HotelTheme.SIDEBAR_WIDTH, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, HotelTheme.BORDER));

        JLabel brand = new JLabel("Hotel");
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 25f));
        brand.setForeground(HotelTheme.TEXT);
        brand.setBorder(BorderFactory.createEmptyBorder(28, 32, 24, 24));
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(BorderFactory.createEmptyBorder(0, 18, 20, 18));

        for (String[] section : SECTIONS) {
            JButton button = createNavigationButton(section[0], section[1]);
            navigationButtons.put(section[1], button);
            menu.add(button);
            menu.add(Box.createRigidArea(new Dimension(0, 6)));
        }

        sidebar.add(menu, BorderLayout.CENTER);
        return sidebar;
    }

    private JButton createNavigationButton(String label, String section) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMargin(new Insets(0, 14, 0, 8));
        button.setFont(HotelTheme.bodyFont().deriveFont(17f));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        button.setPreferredSize(new Dimension(250, 54));
        button.addActionListener(event -> showSection(section));
        return button;
    }

    private JPanel createModulePage(String titleText) {
        JPanel page = new JPanel(new BorderLayout(0, 24));
        page.setBackground(HotelTheme.BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING,
                HotelTheme.PAGE_PADDING, HotelTheme.PAGE_PADDING));

        JLabel title = new JLabel(titleText);
        title.setFont(HotelTheme.bodyBoldFont().deriveFont(30f));
        title.setForeground(HotelTheme.TEXT);
        page.add(title, BorderLayout.NORTH);

        JLabel placeholder = new JLabel("La interfaz de esta sección se construirá en los próximos pasos.");
        placeholder.setFont(HotelTheme.bodyFont());
        placeholder.setForeground(HotelTheme.MUTED_TEXT);
        placeholder.setVerticalAlignment(SwingConstants.TOP);
        placeholder.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 0));
        page.add(placeholder, BorderLayout.CENTER);
        return page;
    }

    private JPanel createSectionView(String section) {
        return switch (section) {
            case "Dashboard" -> new DashboardView();
            case "Habitaciones" -> new HabitacionView();
            case "Huéspedes" -> new HuespedView();
            case "Reservas" -> new ReservaView();
            case "Check-in / Check-out" -> new CheckInOutView();
            case "Pagos" -> new PagoView();
            case "Reportes" -> new ReporteView();
            default -> createModulePage(section);
        };
    }

    private void showSection(String section) {
        cardLayout.show(content, section);
        navigationButtons.forEach((name, button) -> {
            boolean selected = name.equals(section);
            button.setBackground(selected ? HotelTheme.PRIMARY_SELECTED : HotelTheme.SURFACE);
            button.setForeground(selected ? HotelTheme.PRIMARY : HotelTheme.MUTED_TEXT);
            button.setFont(HotelTheme.bodyFont().deriveFont(selected ? Font.BOLD : Font.PLAIN, 17f));
        });
    }

    private void showHotelApp() {
        rootLayout.show(root, "HotelApp");
        showSection("Dashboard");
    }
}
