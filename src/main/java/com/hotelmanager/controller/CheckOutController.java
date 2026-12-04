package com.hotelmanager.controller;

import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.service.EstadiaService;
import com.hotelmanager.service.HabitacionService;
import com.hotelmanager.service.HuespedService;
import com.hotelmanager.service.PagoService;
import com.hotelmanager.service.ReservaService;

import javax.swing.SwingWorker;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Loads current stays with account balances and requests their check-out. */
public final class CheckOutController {
    private final ReservaService reservaService;
    private final HuespedService huespedService;
    private final HabitacionService habitacionService;
    private final PagoService pagoService;
    private final EstadiaService estadiaService;

    public CheckOutController(ReservaService reservaService,
                              HuespedService huespedService,
                              HabitacionService habitacionService,
                              PagoService pagoService,
                              EstadiaService estadiaService) {
        this.reservaService = Objects.requireNonNull(reservaService);
        this.huespedService = Objects.requireNonNull(huespedService);
        this.habitacionService = Objects.requireNonNull(habitacionService);
        this.pagoService = Objects.requireNonNull(pagoService);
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
                    .filter(reserva -> reserva.getEstado() == EstadoReserva.EN_CURSO)
                    .map(reserva -> {
                        Huesped guest = guests.get(reserva.getHuespedId());
                        Habitacion room = rooms.get(reserva.getHabitacionId());
                        try {
                            BigDecimal paid = pagoService.calcularTotalPagado(reserva.getId());
                            BigDecimal balance = pagoService.calcularSaldoPendiente(reserva);
                            return new StayRow(reserva.getId(),
                                    guest == null ? "Huésped " + reserva.getHuespedId()
                                            : guest.getNombre() + " " + guest.getApellido(),
                                    room == null ? "—" : String.valueOf(room.getNumero()),
                                    reserva.getFechaEntrada(), reserva.getFechaSalida(),
                                    reserva.getTotal(), paid, balance);
                        } catch (Exception exception) {
                            throw new RuntimeException(exception);
                        }
                    })
                    .toList();
        }, onLoading, onSuccess, onError);
    }

    public void registrarSalida(Long reservaId,
                                Consumer<Boolean> onLoading,
                                Consumer<Boolean> onSuccess,
                                Consumer<String> onError) {
        ejecutar(() -> {
            estadiaService.registrarSalida(reservaId);
            return true;
        }, onLoading, onSuccess, onError);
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
                    onError.accept("Se interrumpió la operación de check-out.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    if (cause instanceof RuntimeException && cause.getCause() != null) {
                        cause = cause.getCause();
                    }
                    String message = cause instanceof IllegalArgumentException
                            ? cause.getMessage()
                            : "No se pudo completar el check-out. Revisá la conexión con la base de datos.";
                    onError.accept(message);
                }
            }
        }.execute();
    }

    public record StayRow(Long reservaId, String huesped, String habitacion,
                          LocalDate entrada, LocalDate salida,
                          BigDecimal total, BigDecimal pagado, BigDecimal saldo) {
        @Override
        public String toString() {
            return "Reserva " + reservaId + " · " + huesped + " · Hab. " + habitacion;
        }
    }
}
