package com.hotelmanager.controller;

import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.service.EstadiaService;
import com.hotelmanager.service.HabitacionService;
import com.hotelmanager.service.HuespedService;
import com.hotelmanager.service.ReservaService;

import javax.swing.SwingWorker;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Loads eligible arrivals and requests their check-in. */
public final class CheckInController {
    private final ReservaService reservaService;
    private final HuespedService huespedService;
    private final HabitacionService habitacionService;
    private final EstadiaService estadiaService;

    public CheckInController(ReservaService reservaService,
                             HuespedService huespedService,
                             HabitacionService habitacionService,
                             EstadiaService estadiaService) {
        this.reservaService = Objects.requireNonNull(reservaService);
        this.huespedService = Objects.requireNonNull(huespedService);
        this.habitacionService = Objects.requireNonNull(habitacionService);
        this.estadiaService = Objects.requireNonNull(estadiaService);
    }

    public void cargar(Consumer<Boolean> onLoading,
                       Consumer<List<StayRow>> onSuccess,
                       Consumer<String> onError) {
        ejecutar(() -> {
            Map<Long, Huesped> guests = huespedService.listarTodos().stream()
                    .collect(Collectors.toMap(Huesped::getId, guest -> guest));
            Map<Long, Habitacion> rooms = habitacionService.listarTodos().stream()
                    .collect(Collectors.toMap(Habitacion::getId, room -> room));
            return reservaService.listarTodos().stream()
                    .filter(reserva -> reserva.getEstado() == EstadoReserva.CONFIRMADA)
                    .map(reserva -> crearFila(reserva, guests, rooms))
                    .toList();
        }, onLoading, onSuccess, onError);
    }

    public void registrarIngreso(Long reservaId,
                                 Consumer<Boolean> onLoading,
                                 Consumer<Boolean> onSuccess,
                                 Consumer<String> onError) {
        ejecutar(() -> {
            estadiaService.registrarIngreso(reservaId);
            return true;
        }, onLoading, onSuccess, onError);
    }

    private StayRow crearFila(Reserva reserva, Map<Long, Huesped> guests,
                              Map<Long, Habitacion> rooms) {
        Huesped guest = guests.get(reserva.getHuespedId());
        Habitacion room = rooms.get(reserva.getHabitacionId());
        return new StayRow(reserva.getId(),
                guest == null ? "Huésped " + reserva.getHuespedId()
                        : guest.getNombre() + " " + guest.getApellido(),
                room == null ? "—" : String.valueOf(room.getNumero()),
                reserva.getFechaEntrada(), reserva.getFechaSalida());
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
                    onError.accept("Se interrumpió la operación de check-in.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    String message = cause instanceof IllegalArgumentException
                            ? cause.getMessage()
                            : "No se pudo completar el check-in. Revisá la conexión con la base de datos.";
                    onError.accept(message);
                }
            }
        }.execute();
    }

    public record StayRow(Long reservaId, String huesped, String habitacion,
                          LocalDate entrada, LocalDate salida) {
        private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu");

        @Override
        public String toString() {
            return "Reserva " + reservaId + " · " + huesped + " · Hab. " + habitacion
                    + " · " + DATE_FORMAT.format(entrada) + " a " + DATE_FORMAT.format(salida);
        }
    }
}
