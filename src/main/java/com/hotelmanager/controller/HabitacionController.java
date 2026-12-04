package com.hotelmanager.controller;

import com.hotelmanager.model.dao.TipoHabitacionDAO;
import com.hotelmanager.model.entity.Habitacion;
import com.hotelmanager.model.entity.TipoHabitacion;
import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.service.HabitacionService;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Coordinates room directory actions with the existing services and DAOs. */
public final class HabitacionController {
    private final HabitacionService habitacionService;
    private final TipoHabitacionDAO tipoHabitacionDAO;

    public HabitacionController(HabitacionService habitacionService,
                                TipoHabitacionDAO tipoHabitacionDAO) {
        this.habitacionService = Objects.requireNonNull(habitacionService);
        this.tipoHabitacionDAO = Objects.requireNonNull(tipoHabitacionDAO);
    }

    public void cargar(Consumer<Boolean> onLoading,
                       Consumer<RoomSnapshot> onSuccess,
                       Consumer<String> onError) {
        ejecutar(() -> {
            List<Habitacion> habitaciones = habitacionService.listarTodos();
            List<TipoHabitacion> tipos = tipoHabitacionDAO.listarTodos();
            Map<Long, TipoHabitacion> tiposPorId = tipos.stream()
                    .filter(tipo -> tipo.getId() != null)
                    .collect(Collectors.toMap(TipoHabitacion::getId, tipo -> tipo));
            List<RoomRow> rows = habitaciones.stream()
                    .map(habitacion -> new RoomRow(habitacion,
                            tiposPorId.get(habitacion.getTipoId())))
                    .toList();
            return new RoomSnapshot(rows, tipos);
        }, onLoading, onSuccess, onError);
    }

    public List<RoomRow> filtrar(List<RoomRow> rooms, String texto,
                                 Long tipoId, EstadoHabitacion estado) {
        String query = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        return rooms.stream()
                .filter(row -> query.isEmpty()
                        || String.valueOf(row.habitacion().getNumero()).contains(query)
                        || row.tipoNombre().toLowerCase(Locale.ROOT).contains(query))
                .filter(row -> tipoId == null || tipoId.equals(row.habitacion().getTipoId()))
                .filter(row -> estado == null || estado == row.habitacion().getEstado())
                .toList();
    }

    public void guardar(Habitacion habitacion,
                        Consumer<Boolean> onLoading,
                        Consumer<Habitacion> onSuccess,
                        Consumer<String> onError) {
        ejecutar(() -> {
            if (habitacion.getId() == null) {
                return habitacionService.registrar(habitacion);
            }
            if (!habitacionService.actualizar(habitacion)) {
                throw new IllegalArgumentException("No se encontró la habitación para actualizar.");
            }
            return habitacion;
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

    public record RoomRow(Habitacion habitacion, TipoHabitacion tipo) {
        public String tipoNombre() {
            return tipo == null ? "Tipo " + habitacion.getTipoId() : tipo.getNombre();
        }
    }

    public record RoomSnapshot(List<RoomRow> habitaciones, List<TipoHabitacion> tipos) {
    }
}
