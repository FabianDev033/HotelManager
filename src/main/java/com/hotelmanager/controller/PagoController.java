package com.hotelmanager.controller;

import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.model.entity.Pago;
import com.hotelmanager.model.entity.Reserva;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.model.enums.MetodoPago;
import com.hotelmanager.service.HabitacionService;
import com.hotelmanager.service.HuespedService;
import com.hotelmanager.service.PagoService;
import com.hotelmanager.service.ReservaService;

import javax.swing.SwingWorker;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Coordinates reservation account lookup and payment registration. */
public final class PagoController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    private final PagoService pagoService;
    private final ReservaService reservaService;
    private final HuespedService huespedService;
    private final HabitacionService habitacionService;

    public PagoController(PagoService pagoService,
                          ReservaService reservaService,
                          HuespedService huespedService,
                          HabitacionService habitacionService) {
        this.pagoService = Objects.requireNonNull(pagoService);
        this.reservaService = Objects.requireNonNull(reservaService);
        this.huespedService = Objects.requireNonNull(huespedService);
        this.habitacionService = Objects.requireNonNull(habitacionService);
    }

    public void cargarReservas(Consumer<Boolean> onLoading,
                               Consumer<List<ReservationOption>> onSuccess,
                               Consumer<String> onError) {
        ejecutar(() -> {
            Map<Long, Huesped> guests = huespedService.listarTodos().stream()
                    .collect(Collectors.toMap(Huesped::getId, guest -> guest));
            Map<Long, Habitacion> rooms = habitacionService.listarTodos().stream()
                    .collect(Collectors.toMap(Habitacion::getId, room -> room));
            return reservaService.listarTodos().stream()
                    .map(reserva -> {
                        Huesped guest = guests.get(reserva.getHuespedId());
                        Habitacion room = rooms.get(reserva.getHabitacionId());
                        return new ReservationOption(reserva,
                                guest == null ? "Huésped " + reserva.getHuespedId()
                                        : guest.getNombre() + " " + guest.getApellido(),
                                room == null ? "—" : String.valueOf(room.getNumero()));
                    })
                    .toList();
        }, onLoading, onSuccess, onError);
    }

    public void cargarCuenta(Long reservaId,
                             Consumer<Boolean> onLoading,
                             Consumer<AccountData> onSuccess,
                             Consumer<String> onError) {
        ejecutar(() -> {
            Reserva reserva = reservaService.buscarPorId(reservaId)
                    .orElseThrow(() -> new IllegalArgumentException("La reserva ya no existe."));
            List<Pago> payments = pagoService.listarPorReserva(reservaId);
            BigDecimal paid = payments.stream().map(Pago::getMonto)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal balance = pagoService.calcularSaldoPendiente(reserva);
            List<PaymentRow> rows = payments.stream()
                    .sorted((left, right) -> right.getFecha().compareTo(left.getFecha()))
                    .map(payment -> new PaymentRow(DATE_FORMAT.format(payment.getFecha()),
                            payment.getMetodoPago(), payment.getMonto()))
                    .toList();
            return new AccountData(reserva, reserva.getTotal(), paid, balance, rows);
        }, onLoading, onSuccess, onError);
    }

    public void registrar(Long reservaId, BigDecimal amount, MetodoPago method,
                          Consumer<Boolean> onLoading,
                          Consumer<Pago> onSuccess,
                          Consumer<String> onError) {
        ejecutar(() -> pagoService.registrar(new Pago(reservaId, null, amount, method)),
                onLoading, onSuccess, onError);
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
                    onError.accept("Se interrumpió la operación de pago.");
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

    public record ReservationOption(Reserva reserva, String huesped, String habitacion) {
        @Override
        public String toString() {
            return "Reserva " + reserva.getId() + " · " + huesped + " · Hab. " + habitacion
                    + " · " + estadoLabel(reserva.getEstado());
        }

        private static String estadoLabel(EstadoReserva state) {
            return switch (state) {
                case PENDIENTE -> "Pendiente";
                case CONFIRMADA -> "Confirmada";
                case EN_CURSO -> "En curso";
                case FINALIZADA -> "Finalizada";
                case CANCELADA -> "Cancelada";
            };
        }
    }

    public record PaymentRow(String fecha, MetodoPago metodo, BigDecimal monto) {
    }

    public record AccountData(Reserva reserva, BigDecimal total, BigDecimal pagado,
                              BigDecimal saldo, List<PaymentRow> pagos) {
    }
}
