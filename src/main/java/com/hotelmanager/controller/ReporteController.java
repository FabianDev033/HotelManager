package com.hotelmanager.controller;

import com.hotelmanager.model.enums.EstadoHabitacion;
import com.hotelmanager.model.enums.EstadoReserva;
import com.hotelmanager.service.ReporteService;

import javax.swing.SwingWorker;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Builds report data from the existing reporting service and exports CSV. */
public final class ReporteController {
    private static final Locale AR_LOCALE = Locale.forLanguageTag("es-AR");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = Objects.requireNonNull(reporteService);
    }

    public void generar(ReportType tipo, LocalDate desde, LocalDate hasta,
                        Consumer<Boolean> onLoading,
                        Consumer<ReportData> onSuccess,
                        Consumer<String> onError) {
        ejecutar(() -> switch (tipo) {
            case INGRESOS -> ingresos(desde, hasta);
            case OCUPACION -> ocupacion();
            case RESERVAS -> reservas(desde, hasta);
        }, onLoading, onSuccess, onError);
    }

    public void exportarCsv(ReportData data, Path destination,
                            Consumer<Boolean> onLoading,
                            Consumer<Path> onSuccess,
                            Consumer<String> onError) {
        ejecutar(() -> {
            escribirCsv(data, destination);
            return destination;
        }, onLoading, onSuccess, onError);
    }

    private ReportData ingresos(LocalDate desde, LocalDate hasta) throws Exception {
        BigDecimal total = reporteService.calcularIngresos(desde, hasta);
        String period = DATE_FORMAT.format(desde) + " - " + DATE_FORMAT.format(hasta);
        return new ReportData(ReportType.INGRESOS, "Ingresos cobrados", period,
                new String[]{"Concepto", "Período", "Importe"},
                List.of(List.of("Pagos recibidos", period, currency(total))),
                "Total ingresado", currency(total));
    }

    private ReportData ocupacion() throws Exception {
        Map<EstadoHabitacion, Long> counts = reporteService.contarHabitacionesPorEstado();
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        NumberFormat percentFormat = NumberFormat.getPercentInstance(AR_LOCALE);
        percentFormat.setMaximumFractionDigits(1);
        List<List<String>> rows = new ArrayList<>();
        for (EstadoHabitacion state : EstadoHabitacion.values()) {
            long count = counts.getOrDefault(state, 0L);
            double fraction = total == 0 ? 0 : (double) count / total;
            rows.add(List.of(roomStateLabel(state), String.valueOf(count), percentFormat.format(fraction)));
        }
        return new ReportData(ReportType.OCUPACION, "Estado actual por habitación", "Al momento de generar",
                new String[]{"Estado", "Habitaciones", "Porcentaje"}, rows,
                "Total de habitaciones", String.valueOf(total));
    }

    private ReportData reservas(LocalDate desde, LocalDate hasta) throws Exception {
        long countInPeriod = reporteService.contarReservasEntreFechas(desde, hasta);
        Map<EstadoReserva, Long> countsByState = reporteService.contarReservasPorEstado();
        String period = DATE_FORMAT.format(desde) + " - " + DATE_FORMAT.format(hasta);
        List<List<String>> rows = new ArrayList<>();
        rows.add(List.of("Reservas con entrada en el período", String.valueOf(countInPeriod), period));
        for (EstadoReserva state : EstadoReserva.values()) {
            rows.add(List.of("Estado actual · " + reservationStateLabel(state),
                    String.valueOf(countsByState.getOrDefault(state, 0L)), "Todas las fechas"));
        }
        return new ReportData(ReportType.RESERVAS, "Reservas", period,
                new String[]{"Concepto", "Cantidad", "Período"}, rows,
                "Reservas con entrada en el período", String.valueOf(countInPeriod));
    }

    private void escribirCsv(ReportData data, Path destination) throws Exception {
        Objects.requireNonNull(data);
        Objects.requireNonNull(destination);
        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
            writer.write(csv(data.tipo().label()));
            writer.newLine();
            writer.write(csv("Período") + ";" + csv(data.periodo()));
            writer.newLine();
            writer.newLine();
            writer.write(String.join(";", java.util.Arrays.stream(data.encabezados())
                    .map(this::csv).toList()));
            writer.newLine();
            for (List<String> row : data.filas()) {
                writer.write(String.join(";", row.stream().map(this::csv).toList()));
                writer.newLine();
            }
            writer.newLine();
            writer.write(csv(data.totalLabel()) + ";" + csv(data.totalValue()));
            writer.newLine();
        }
    }

    private String csv(String value) {
        String safeValue = value == null ? "" : value;
        return "\"" + safeValue.replace("\"", "\"\"") + "\"";
    }

    private String currency(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(AR_LOCALE).format(value);
    }

    private String roomStateLabel(EstadoHabitacion state) {
        return switch (state) {
            case DISPONIBLE -> "Disponible";
            case OCUPADA -> "Ocupada";
            case MANTENIMIENTO -> "Mantenimiento";
            case LIMPIEZA -> "Limpieza";
        };
    }

    private String reservationStateLabel(EstadoReserva state) {
        return switch (state) {
            case PENDIENTE -> "Pendiente";
            case CONFIRMADA -> "Confirmada";
            case EN_CURSO -> "En curso";
            case FINALIZADA -> "Finalizada";
            case CANCELADA -> "Cancelada";
        };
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
                    onError.accept("Se interrumpió la generación del reporte.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    String message = cause instanceof IllegalArgumentException
                            ? cause.getMessage()
                            : cause instanceof IOException
                                    ? "No se pudo exportar el CSV. Revisá la ruta y los permisos del archivo."
                                    : "No se pudo completar el reporte. Revisá la conexión con la base de datos.";
                    onError.accept(message);
                }
            }
        }.execute();
    }

    public enum ReportType {
        INGRESOS("Ingresos"),
        OCUPACION("Ocupación"),
        RESERVAS("Reservas");

        private final String label;

        ReportType(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public record ReportData(ReportType tipo, String titulo, String periodo,
                             String[] encabezados, List<List<String>> filas,
                             String totalLabel, String totalValue) {
    }
}
