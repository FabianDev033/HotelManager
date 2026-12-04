package com.hotelmanager;

import com.hotelmanager.controller.DashboardController;
import com.hotelmanager.controller.HabitacionController;
import com.hotelmanager.controller.HuespedController;
import com.hotelmanager.controller.LoginController;
import com.hotelmanager.controller.ReservaController;
import com.hotelmanager.controller.CheckInController;
import com.hotelmanager.controller.CheckOutController;
import com.hotelmanager.controller.PagoController;
import com.hotelmanager.controller.ReporteController;
import com.hotelmanager.model.dao.HabitacionDAO;
import com.hotelmanager.model.dao.HuespedDAO;
import com.hotelmanager.model.dao.PagoDAO;
import com.hotelmanager.model.dao.ReservaDAO;
import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.dao.UsuarioDAO;
import com.hotelmanager.service.AuthService;
import com.hotelmanager.service.DisponibilidadService;
import com.hotelmanager.service.EstadiaService;
import com.hotelmanager.service.HabitacionService;
import com.hotelmanager.service.HuespedService;
import com.hotelmanager.service.PagoService;
import com.hotelmanager.service.ReporteService;
import com.hotelmanager.service.ReservaService;
import com.hotelmanager.view.MainView;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception exception) {
                // Swing conserva su apariencia predeterminada si no puede cargar la del sistema.
            }

            HotelTheme.apply();
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            HuespedDAO huespedDAO = new HuespedDAO();
            HabitacionDAO habitacionDAO = new HabitacionDAO();
            ReservaDAO reservaDAO = new ReservaDAO();
            PagoDAO pagoDAO = new PagoDAO();
            TipoHabitacionDAO tipoHabitacionDAO = new TipoHabitacionDAO();

            AuthService authService = new AuthService(usuarioDAO);
            LoginController loginController = new LoginController(authService);
            HuespedService huespedService = new HuespedService(huespedDAO);
            HuespedController huespedController = new HuespedController(huespedService);
            HabitacionService habitacionService = new HabitacionService(
                    habitacionDAO, tipoHabitacionDAO);
            HabitacionController habitacionController = new HabitacionController(
                    habitacionService, tipoHabitacionDAO);
            DisponibilidadService disponibilidadService = new DisponibilidadService(
                    habitacionDAO, reservaDAO, tipoHabitacionDAO);
            ReservaService reservaService = new ReservaService(
                    reservaDAO, huespedDAO, tipoHabitacionDAO, disponibilidadService);
            ReservaController reservaController = new ReservaController(
                    reservaService, disponibilidadService, huespedService,
                    habitacionService, tipoHabitacionDAO);
            PagoService pagoService = new PagoService(pagoDAO, reservaDAO);
            PagoController pagoController = new PagoController(
                    pagoService, reservaService, huespedService, habitacionService);
            EstadiaService estadiaService = new EstadiaService();
            CheckInController checkInController = new CheckInController(
                    reservaService, huespedService, habitacionService, estadiaService);
            CheckOutController checkOutController = new CheckOutController(
                    reservaService, huespedService, habitacionService, pagoService, estadiaService);
            ReporteService reporteService = new ReporteService(
                    pagoDAO, reservaDAO, habitacionDAO);
            ReporteController reporteController = new ReporteController(reporteService);
            DashboardController dashboardController = new DashboardController(
                    huespedService, habitacionService, reservaService,
                    reporteService, tipoHabitacionDAO);
            new MainView(loginController, dashboardController, huespedController,
                    habitacionController, reservaController,
                    checkInController, checkOutController, pagoController,
                    reporteController).setVisible(true);
        });
    }
}
