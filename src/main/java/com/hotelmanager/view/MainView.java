package com.hotelmanager.view;

import com.hotelmanager.controller.DashboardController;
import com.hotelmanager.controller.HabitacionController;
import com.hotelmanager.controller.HuespedController;
import com.hotelmanager.controller.LoginController;
import com.hotelmanager.controller.ReservaController;
import com.hotelmanager.controller.CheckInController;
import com.hotelmanager.controller.CheckOutController;
import com.hotelmanager.controller.PagoController;
import com.hotelmanager.controller.ReporteController;
import com.hotelmanager.model.entity.Usuario;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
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
    private final DashboardController dashboardController;
    private final HuespedController huespedController;
    private final HabitacionController habitacionController;
    private final ReservaController reservaController;
    private final CheckInController checkInController;
    private final CheckOutController checkOutController;
    private final PagoController pagoController;
    private final ReporteController reporteController;
    private final LoginView loginView;
    private final JLabel currentUserLabel = new JLabel(" ");
    private DashboardView dashboardView;
    private HabitacionView habitacionView;
    private HuespedView huespedView;
    private ReservaView reservaView;
    private CheckInOutView checkInOutView;
    private PagoView pagoView;
    private ReporteView reporteView;
    private Usuario usuarioActual;

    public MainView(LoginController loginController,
                    DashboardController dashboardController,
                    HuespedController huespedController,
                    HabitacionController habitacionController,
                    ReservaController reservaController,
                    CheckInController checkInController,
                    CheckOutController checkOutController,
                    PagoController pagoController,
                    ReporteController reporteController) {
        super("Hotel Manager");
        this.dashboardController = dashboardController;
        this.huespedController = huespedController;
        this.habitacionController = habitacionController;
        this.reservaController = reservaController;
        this.checkInController = checkInController;
        this.checkOutController = checkOutController;
        this.pagoController = pagoController;
        this.reporteController = reporteController;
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

        loginView = new LoginView(loginController, this::showHotelApp);
        root.add(loginView, "Login");
        root.add(hotelApp, "HotelApp");
        add(root, BorderLayout.CENTER);
        showSection("Dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(HotelTheme.SURFACE);
        sidebar.setPreferredSize(new Dimension(HotelTheme.SIDEBAR_WIDTH, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, HotelTheme.BORDER));

        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("Hotel Manager");
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 23f));
        brand.setForeground(HotelTheme.TEXT);
        brand.setBorder(BorderFactory.createEmptyBorder(28, 24, 8, 16));
        identity.add(brand);
        currentUserLabel.setFont(HotelTheme.bodyFont().deriveFont(13f));
        currentUserLabel.setForeground(HotelTheme.MUTED_TEXT);
        currentUserLabel.setBorder(BorderFactory.createEmptyBorder(0, 24, 20, 16));
        identity.add(currentUserLabel);
        sidebar.add(identity, BorderLayout.NORTH);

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

        JButton logout = new JButton("Cerrar sesión");
        HotelTheme.styleSecondaryButton(logout);
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setMargin(new Insets(10, 14, 10, 8));
        logout.setBorder(BorderFactory.createEmptyBorder(12, 32, 18, 24));
        logout.setFocusPainted(false);
        logout.addActionListener(event -> cerrarSesion());
        JPanel logoutContainer = new JPanel(new BorderLayout());
        logoutContainer.setOpaque(false);
        logoutContainer.setBorder(BorderFactory.createEmptyBorder(8, 18, 20, 18));
        logoutContainer.add(logout, BorderLayout.CENTER);
        sidebar.add(logoutContainer, BorderLayout.SOUTH);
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
            case "Dashboard" -> {
                dashboardView = new DashboardView(dashboardController);
                yield dashboardView;
            }
            case "Habitaciones" -> {
                habitacionView = new HabitacionView(habitacionController);
                yield habitacionView;
            }
            case "Huéspedes" -> {
                huespedView = new HuespedView(huespedController);
                yield huespedView;
            }
            case "Reservas" -> {
                reservaView = new ReservaView(reservaController);
                yield reservaView;
            }
            case "Check-in / Check-out" -> {
                checkInOutView = new CheckInOutView(checkInController, checkOutController);
                yield checkInOutView;
            }
            case "Pagos" -> {
                pagoView = new PagoView(pagoController);
                yield pagoView;
            }
            case "Reportes" -> {
                reporteView = new ReporteView(reporteController);
                yield reporteView;
            }
            default -> createModulePage(section);
        };
    }

    private void showSection(String section) {
        cardLayout.show(content, section);
        if ("Dashboard".equals(section) && usuarioActual != null && dashboardView != null) {
            dashboardView.actualizar();
        }
        if ("Habitaciones".equals(section) && usuarioActual != null && habitacionView != null) {
            habitacionView.actualizar();
        }
        if ("Huéspedes".equals(section) && usuarioActual != null && huespedView != null) {
            huespedView.actualizar();
        }
        if ("Reservas".equals(section) && usuarioActual != null && reservaView != null) {
            reservaView.actualizar();
        }
        if ("Check-in / Check-out".equals(section) && usuarioActual != null && checkInOutView != null) {
            checkInOutView.actualizar();
        }
        if ("Pagos".equals(section) && usuarioActual != null && pagoView != null) {
            pagoView.actualizar();
        }
        if ("Reportes".equals(section) && usuarioActual != null && reporteView != null) {
            reporteView.actualizar();
        }
        navigationButtons.forEach((name, button) -> {
            boolean selected = name.equals(section);
            button.setBackground(selected ? HotelTheme.PRIMARY_SELECTED : HotelTheme.SURFACE);
            button.setForeground(selected ? HotelTheme.PRIMARY : HotelTheme.MUTED_TEXT);
            button.setFont(HotelTheme.bodyFont().deriveFont(selected ? Font.BOLD : Font.PLAIN, 17f));
        });
    }

    private void showHotelApp(Usuario usuario) {
        usuarioActual = usuario;
        currentUserLabel.setText(usuario.getUsername() + " · " + rolLabel(usuario));
        rootLayout.show(root, "HotelApp");
        showSection("Dashboard");
    }

    private void cerrarSesion() {
        int answer = JOptionPane.showConfirmDialog(this,
                "¿Querés cerrar la sesión de " + usuarioActual.getUsername() + "?",
                "Cerrar sesión", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        usuarioActual = null;
        currentUserLabel.setText(" ");
        loginView.limpiarFormulario();
        rootLayout.show(root, "Login");
    }

    private String rolLabel(Usuario usuario) {
        if (usuario.getRol() == null) {
            return "";
        }
        return switch (usuario.getRol()) {
            case ADMIN -> "Administrador";
            case RECEPCIONISTA -> "Recepcionista";
        };
    }
}
