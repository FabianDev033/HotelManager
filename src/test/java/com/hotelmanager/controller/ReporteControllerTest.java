package com.hotelmanager.controller;

import com.hotelmanager.model.enums.*;
import com.hotelmanager.service.ReporteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReporteControllerTest {
    @Mock ReporteService service; @InjectMocks ReporteController controller;

    @Test void generaReporteDeIngresosConPeriodoYTotal() throws Exception {
        when(service.calcularIngresos(LocalDate.of(2026,1,1),LocalDate.of(2026,1,31))).thenReturn(new BigDecimal("1234.50"));
        AsyncResult<ReporteController.ReportData> result=new AsyncResult<>();
        controller.generar(ReporteController.ReportType.INGRESOS,LocalDate.of(2026,1,1),LocalDate.of(2026,1,31),x->{},result.success(),result.failure());
        var data=result.awaitValue(); assertEquals("Ingresos cobrados",data.titulo()); assertEquals("01/01/2026 - 31/01/2026",data.periodo());
        assertEquals("Total ingresado",data.totalLabel()); assertTrue(data.totalValue().contains("1.234")); assertEquals(1,data.filas().size());
    }

    @Test void generaOcupacionIncluyendoEstadosSinRegistros() throws Exception {
        Map<EstadoHabitacion,Long> counts=new EnumMap<>(EstadoHabitacion.class); counts.put(EstadoHabitacion.DISPONIBLE,2L); counts.put(EstadoHabitacion.OCUPADA,1L);
        when(service.contarHabitacionesPorEstado()).thenReturn(counts);
        AsyncResult<ReporteController.ReportData> result=new AsyncResult<>(); controller.generar(ReporteController.ReportType.OCUPACION,null,null,x->{},result.success(),result.failure());
        var data=result.awaitValue(); assertEquals(4,data.filas().size()); assertEquals("3",data.totalValue()); assertEquals("Mantenimiento",data.filas().get(2).get(0)); assertEquals("0",data.filas().get(2).get(1));
    }

    @Test void generaReservasConConteoYEstados() throws Exception {
        when(service.contarReservasEntreFechas(any(),any())).thenReturn(5L); when(service.contarReservasPorEstado()).thenReturn(Map.of(EstadoReserva.CONFIRMADA,3L));
        AsyncResult<ReporteController.ReportData> result=new AsyncResult<>(); controller.generar(ReporteController.ReportType.RESERVAS,LocalDate.of(2026,2,1),LocalDate.of(2026,2,28),x->{},result.success(),result.failure());
        var data=result.awaitValue(); assertEquals(6,data.filas().size()); assertEquals("5",data.totalValue()); assertTrue(data.filas().get(2).get(0).contains("Confirmada"));
    }

    @Test void exportaCsvUtf8ConEscapeDeComillas(@TempDir Path temp) throws Exception {
        Path output=temp.resolve("reporte.csv"); var data=new ReporteController.ReportData(ReporteController.ReportType.RESERVAS,
                "Título","Período",new String[]{"Concepto","Detalle"},java.util.List.of(java.util.List.of("A;B","Dijo \"hola\"")),"Total","1");
        AsyncResult<Path> result=new AsyncResult<>(); controller.exportarCsv(data,output,x->{},result.success(),result.failure());
        assertEquals(output,result.awaitValue()); String csv=Files.readString(output);
        assertTrue(csv.contains("\"Dijo \"\"hola\"\"\"")); assertTrue(csv.contains("\"A;B\"")); assertTrue(csv.contains("\"Período\""));
    }

    @Test void traduceErroresDePeriodoYRutaDeExportacion(@TempDir Path temp) throws Exception {
        LocalDate from=LocalDate.of(2026,2,2), to=LocalDate.of(2026,2,1);
        when(service.calcularIngresos(from,to)).thenThrow(new IllegalArgumentException("La fecha final no puede ser anterior a la inicial."));
        AsyncResult<ReporteController.ReportData> invalid=new AsyncResult<>();
        controller.generar(ReporteController.ReportType.INGRESOS,from,to,x->{},invalid.success(),invalid.failure());
        assertEquals("La fecha final no puede ser anterior a la inicial.",invalid.awaitError());
        var data=new ReporteController.ReportData(ReporteController.ReportType.OCUPACION,"Reporte","Ahora",
                new String[]{"Estado"},java.util.List.of(),"Total","0");
        AsyncResult<Path> ioError=new AsyncResult<>();
        controller.exportarCsv(data,temp.resolve("no-existe").resolve("reporte.csv"),x->{},ioError.success(),ioError.failure());
        assertTrue(ioError.awaitError().contains("ruta y los permisos"));
    }
}
