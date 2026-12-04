package com.hotelmanager.controller;

import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.service.HabitacionService;
import com.hotelmanager.service.HuespedService;
import com.hotelmanager.service.ReporteService;
import com.hotelmanager.service.ReservaService;

import javax.swing.SwingWorker;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Loads and summarizes the data shown in the hotel dashboard. */
public final class DashboardController {
    private static final ZoneId HOTEL_ZONE = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final HuespedService huespedService;
    private final HabitacionService habitacionService;
    private final ReservaService reservaService;
    private final ReporteService reporteService;
    private final TipoHabitacionDAO tipoHabitacionDAO;

    public DashboardController(
            HuespedService huespedService,
            HabitacionService habitacionService,
            ReservaService reservaService,
            ReporteService reporteService,
            TipoHabitacionDAO tipoHabitacionDAO) {
        this.huespedService = Objects.requireNonNull(huespedService);
        this.habitacionService = Objects.requireNonNull(habitacionService);
        this.reservaService = Objects.requireNonNull(reservaService);
        this.reporteService = Objects.requireNonNull(reporteService);
        this.tipoHabitacionDAO = Objects.requireNonNull(tipoHabitacionDAO);
    }

    public void cargar(Consumer<Boolean> onLoading,
                       Consumer<DashboardData> onSuccess,
                       Consumer<String> onError) {
        SwingWorker<DashboardData, Void> worker = new SwingWorker<>() {
            @Override
            protected DashboardData doInBackground() throws Exception {
                return construirDatos();
            }

            @Override
            protected void done() {
                onLoading.accept(false);
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    onError.accept("Se interrumpió la carga del dashboard.");
                } catch (Exception exception) {
                    onError.accept("No se pudieron cargar los datos del dashboard. Revisá la conexión.");
                }
            }
        };
        onLoading.accept(true);
        worker.execute();
    }

    private DashboardData construirDatos() throws Exception {
        LocalDate hoy = LocalDate.now(HOTEL_ZONE);
        LocalDate inicioMes = hoy.withDayOfMonth(1);

        List<Huesped> huespedes = huespedService.listarTodos();
        List<Habitacion> habitaciones = habitacionService.listarTodos();
        List<Reserva> reservas = reservaService.listarTodos();
        List<TipoHabitacion> tipos = tipoHabitacionDAO.listarTodos();

        Map<Long, Huesped> huespedesPorId = huespedes.stream()
                .filter(huesped -> huesped.getId() != null)
                .collect(Collectors.toMap(Huesped::getId, huesped -> huesped));
        Map<Long, Habitacion> habitacionesPorId = habitaciones.stream()
                .filter(habitacion -> habitacion.getId() != null)
                .collect(Collectors.toMap(Habitacion::getId, habitacion -> habitacion));
        long habitacionesOperativas = habitaciones.stream()
                .filter(habitacion -> habitacion.getEstado() == EstadoHabitacion.DISPONIBLE
                        || habitacion.getEstado() == EstadoHabitacion.OCUPADA)
                .count();
        long habitacionesOcupadas = habitaciones.stream()
                .filter(habitacion -> habitacion.getEstado() == EstadoHabitacion.OCUPADA)
                .count();
        int porcentajeOcupacion = habitacionesOperativas == 0 ? 0
                : (int) Math.round(habitacionesOcupadas * 100.0 / habitacionesOperativas);

        long habitacionesDisponibles = habitaciones.stream()
                .filter(habitacion -> habitacion.getEstado() == EstadoHabitacion.DISPONIBLE)
                .count();
        long reservasActivas = reservas.stream()
                .filter(reserva -> reserva.getEstado() == EstadoReserva.PENDIENTE
                        || reserva.getEstado() == EstadoReserva.CONFIRMADA
                        || reserva.getEstado() == EstadoReserva.EN_CURSO)
                .count();

        BigDecimal ingresos = reporteService.calcularIngresos(inicioMes, hoy);
        List<ArrivalRow> llegadas = reservas.stream()
                .filter(reserva -> reserva.getEstado() == EstadoReserva.CONFIRMADA
                        && hoy.equals(reserva.getFechaEntrada()))
                .map(reserva -> {
                    Huesped huesped = huespedesPorId.get(reserva.getHuespedId());
                    Habitacion habitacion = habitacionesPorId.get(reserva.getHabitacionId());
                    return new ArrivalRow(
                            huesped == null ? "Huésped " + reserva.getHuespedId()
                                    : huesped.getNombre() + " " + huesped.getApellido(),
                            habitacion == null ? "—" : String.valueOf(habitacion.getNumero()),
                            reserva.getFechaSalida() == null ? "—" : DATE_FORMAT.format(reserva.getFechaSalida()));
                })
                .toList();

        List<TypeOccupancy> ocupacionPorTipo = new ArrayList<>();
        for (TipoHabitacion tipo : tipos) {
            List<Habitacion> habitacionesDelTipo = habitaciones.stream()
                    .filter(habitacion -> tipo.getId().equals(habitacion.getTipoId()))
                    .filter(habitacion -> habitacion.getEstado() == EstadoHabitacion.DISPONIBLE
                            || habitacion.getEstado() == EstadoHabitacion.OCUPADA)
                    .toList();
            long ocupadas = habitacionesDelTipo.stream()
                    .filter(habitacion -> habitacion.getEstado() == EstadoHabitacion.OCUPADA)
                    .count();
            int porcentaje = habitacionesDelTipo.isEmpty() ? 0
                    : (int) Math.round(ocupadas * 100.0 / habitacionesDelTipo.size());
            ocupacionPorTipo.add(new TypeOccupancy(tipo.getNombre(), porcentaje));
        }

        return new DashboardData(
                porcentajeOcupacion + "%",
                String.valueOf(habitacionesDisponibles),
                String.valueOf(reservasActivas),
                NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR")).format(ingresos),
                llegadas,
                ocupacionPorTipo);
    }

    public record ArrivalRow(String huesped, String habitacion, String salida) {
    }

    public record TypeOccupancy(String tipo, int porcentaje) {
    }

    public record DashboardData(
            String ocupacion,
            String habitacionesDisponibles,
            String reservasActivas,
            String ingresosMes,
            List<ArrivalRow> llegadas,
            List<TypeOccupancy> ocupacionPorTipo) {
    }
}
