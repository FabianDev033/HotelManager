package com.hotelmanager.controller;

import com.hotelmanager.model.entity.Huesped;
import com.hotelmanager.service.HuespedService;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Coordinates guest directory actions with the guest service. */
public final class HuespedController {
    private final HuespedService huespedService;

    public HuespedController(HuespedService huespedService) {
        this.huespedService = Objects.requireNonNull(huespedService);
    }

    public void cargar(Consumer<Boolean> onLoading,
                       Consumer<List<Huesped>> onSuccess,
                       Consumer<String> onError) {
        ejecutar(huespedService::listarTodos, onLoading, onSuccess, onError);
    }

    public List<Huesped> filtrar(List<Huesped> huespedes, String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return List.copyOf(huespedes);
        }
        String query = criterio.trim().toLowerCase(Locale.ROOT);
        return huespedes.stream()
                .filter(huesped -> texto(huesped.getNombre(), huesped.getApellido(),
                                huesped.getDocumento(), huesped.getTelefono(), huesped.getEmail())
                        .contains(query))
                .toList();
    }

    public void guardar(Huesped huesped,
                        Consumer<Boolean> onLoading,
                        Consumer<Huesped> onSuccess,
                        Consumer<String> onError) {
        ejecutar(() -> {
            if (huesped.getId() == null) {
                return huespedService.registrar(huesped);
            }
            if (!huespedService.actualizar(huesped)) {
                throw new IllegalArgumentException("No se encontró el huésped para actualizar.");
            }
            return huesped;
        }, onLoading, onSuccess, onError);
    }

    public void eliminar(Long id,
                         Consumer<Boolean> onLoading,
                         Consumer<Boolean> onSuccess,
                         Consumer<String> onError) {
        ejecutar(() -> huespedService.eliminar(id), onLoading, onSuccess, onError);
    }

    private String texto(String... valores) {
        return String.join(" ", java.util.Arrays.stream(valores)
                .filter(Objects::nonNull)
                .map(value -> value.toLowerCase(Locale.ROOT))
                .toList());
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
}
