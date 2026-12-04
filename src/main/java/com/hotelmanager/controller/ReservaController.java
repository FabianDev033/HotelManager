package com.hotelmanager.controller;

import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.service.DisponibilidadService;
import com.hotelmanager.service.HabitacionService;
import com.hotelmanager.service.HuespedService;
import com.hotelmanager.service.ReservaService;

import javax.swing.SwingWorker;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Coordinates reservation listing, availability and state transitions. */
public final class ReservaController {
    private final ReservaService reservaService;
    private final DisponibilidadService disponibilidadService;
    private final HuespedService huespedService;
    private final HabitacionService habitacionService;
    private final TipoHabitacionDAO tipoHabitacionDAO;

    public ReservaController(ReservaService reservaService,
                             DisponibilidadService disponibilidadService,
                             HuespedService huespedService,
                             HabitacionService habitacionService,
                             TipoHabitacionDAO tipoHabitacionDAO) {
        this.reservaService = Objects.requireNonNull(reservaService);
        this.disponibilidadService = Objects.requireNonNull(disponibilidadService);
        this.huespedService = Objects.requireNonNull(huespedService);
        this.habitacionService = Objects.requireNonNull(habitacionService);
        this.tipoHabitacionDAO = Objects.requireNonNull(tipoHabitacionDAO);
    }

    public void cargar(Consumer<Boolean> onLoading,
                       Consumer<ReservationSnapshot> onSuccess,
                       Consumer<String> onError) {
        ejecutar(() -> {
            List<Huesped> huespedes = huespedService.listarTodos();
            List<Habitacion> habitaciones = habitacionService.listarTodos();
            List<Reserva> reservas = reservaService.listarTodos();
            Map<Long, Huesped> guestById = huespedes.stream()
                    .filter(huesped -> huesped.getId() != null)
                    .collect(Collectors.toMap(Huesped::getId, huesped -> huesped));
            Map<Long, Habitacion> roomById = habitaciones.stream()
                    .filter(habitacion -> habitacion.getId() != null)
                    .collect(Collectors.toMap(Habitacion::getId, habitacion -> habitacion));
            List<ReservationRow> rows = reservas.stream()
                    .map(reserva -> {
                        Huesped guest = guestById.get(reserva.getHuespedId());
                        Habitacion room = roomById.get(reserva.getHabitacionId());
                        return new ReservationRow(reserva,
                                guest == null ? "Huésped " + reserva.getHuespedId()
                                        : guest.getNombre() + " " + guest.getApellido(),
                                guest == null ? "" : guest.getDocumento(),
                                room == null ? "—" : String.valueOf(room.getNumero()));
                    })
                    .toList();
            return new ReservationSnapshot(rows, huespedes);
        }, onLoading, onSuccess, onError);
    }

    public List<ReservationRow> filtrar(List<ReservationRow> rows,
                                        String guestQuery,
                                        EstadoReserva estado,
                                        LocalDate desde,
                                        LocalDate hasta) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new IllegalArgumentException("La fecha Hasta no puede ser anterior a Desde.");
        }
        String query = guestQuery == null ? "" : guestQuery.trim().toLowerCase(Locale.ROOT);
        return rows.stream()
                .filter(row -> query.isEmpty()
                        || (row.huesped() + " " + row.documento()).toLowerCase(Locale.ROOT).contains(query))
                .filter(row -> estado == null || estado == row.reserva().getEstado())
                .filter(row -> desde == null || !row.reserva().getFechaSalida().isBefore(desde))
                .filter(row -> hasta == null || !row.reserva().getFechaEntrada().isAfter(hasta))
                .toList();
    }

    public void buscarDisponibles(LocalDate entrada, LocalDate salida, Integer personas,
                                  Consumer<Boolean> onLoading,
                                  Consumer<List<RoomOption>> onSuccess,
                                  Consumer<String> onError) {
        ejecutar(() -> {
            List<Habitacion> disponibles = disponibilidadService.buscarDisponibles(entrada, salida, personas);
            Map<Long, TipoHabitacion> typeById = tipoHabitacionDAO.listarTodos().stream()
                    .filter(tipo -> tipo.getId() != null)
                    .collect(Collectors.toMap(TipoHabitacion::getId, tipo -> tipo));
            return disponibles.stream()
                    .map(room -> new RoomOption(room,
                            typeById.get(room.getTipoId())))
                    .toList();
        }, onLoading, onSuccess, onError);
    }

    public void crear(Long huespedId, Long habitacionId, LocalDate entrada,
                      LocalDate salida, Integer personas,
                      Consumer<Boolean> onLoading,
                      Consumer<Reserva> onSuccess,
                      Consumer<String> onError) {
        ejecutar(() -> reservaService.registrar(
                        huespedId, habitacionId, entrada, salida, personas),
                onLoading, onSuccess, onError);
    }

    public void confirmar(Long reservaId,
                          Consumer<Boolean> onLoading,
                          Consumer<Boolean> onSuccess,
                          Consumer<String> onError) {
        ejecutar(() -> reservaService.confirmar(reservaId), onLoading, onSuccess, onError);
    }

    public void cancelar(Long reservaId,
                         Consumer<Boolean> onLoading,
                         Consumer<Boolean> onSuccess,
                         Consumer<String> onError) {
        ejecutar(() -> reservaService.cancelar(reservaId), onLoading, onSuccess, onError);
    }

    private <T> void ejecutar(Callable<T> operacion,
                              Consumer<Boolean> onLoading,
                              Consumer<T> onSuccess,
                              Consumer<String> onError) {
        onLoading.accept(true);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return operacion.call();
            }

            @Override
            protected void done() {
                onLoading.accept(false);
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    onError.accept("Se interrumpió la operación.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    String message = cause instanceof IllegalArgumentException
                            ? cause.getMessage()
                            : "No se pudo completar la operación. Revisá la conexión con la base de datos.";
                    onError.accept(message);
                }
            }
        }.execute();
    }

    public record ReservationRow(Reserva reserva, String huesped, String documento, String habitacion) {
    }

    public record RoomOption(Habitacion habitacion, TipoHabitacion tipo) {
        public String descripcion() {
            String name = tipo == null ? "Tipo " + habitacion.getTipoId() : tipo.getNombre();
            Integer capacity = tipo == null ? null : tipo.getCapacidad();
            BigDecimal price = tipo == null ? null : tipo.getPrecioPorNoche();
            return "N° " + habitacion.getNumero() + " · " + name
                    + " · capacidad " + (capacity == null ? "—" : capacity)
                    + " · " + (price == null ? "—" : price.toPlainString()) + " / noche";
        }
    }

    public record ReservationSnapshot(List<ReservationRow> reservas, List<Huesped> huespedes) {
    }
}
