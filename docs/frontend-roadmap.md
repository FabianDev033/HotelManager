# Roadmap de funcionalidad del frontend

## Objetivo y estado actual

Completar la aplicación Swing para que cada pantalla trabaje con datos reales y permita ejecutar los flujos diarios del hotel. Las vistas actuales ya definen una base visual, pero las tablas y formularios usan valores de ejemplo; los nueve controladores están vacíos y las vistas no están conectadas a servicios. La capa de servicios cubre autenticación, huéspedes, habitaciones, disponibilidad, reservas, pagos y consultas básicas para reportes. Faltan los flujos de check-in/check-out, edición de reservas y operaciones de tipos de habitación.

## Orden sugerido

1. **Cableado de aplicación y componentes comunes**: crear DAOs/servicios al iniciar, conectar navegación y sesión, definir manejo común de errores, estados de carga/vacío y formatos de fecha y moneda.
2. **Login**: habilitar acceso real y proteger el menú según la sesión.
3. **Huéspedes y habitaciones**: completar los catálogos requeridos por las reservas.
4. **Reservas**: disponibilidad, alta, consulta y ciclo de estados.
5. **Check-in/check-out y pagos**: cerrar el flujo de estadía y cuenta.
6. **Dashboard y reportes**: mostrar agregados derivados de operaciones reales.
7. **Revisión integral de navegación, errores y accesibilidad de teclado**.

Cada pantalla debe delegar las reglas al Service y usar su Controller para coordinar eventos; la vista no debe consultar DAO ni contener reglas de negocio. Las operaciones JDBC deben ejecutarse fuera del Event Dispatch Thread (por ejemplo, con `SwingWorker`) y actualizar Swing al terminar.

## Roadmap por vista

### Login (`LoginView` / `MainView`)

- Reemplazar el callback visual por autenticación mediante `LoginController` y `AuthService`.
- Quitar credenciales de ejemplo precargadas; permitir Enter, mostrar/ocultar contraseña si se desea y deshabilitar el botón durante el intento.
- Mostrar errores de credenciales y de conexión sin revelar detalles internos; limpiar el arreglo de contraseña después de usarlo.
- Construir la sesión con usuario y rol autenticados; solo mostrar la aplicación al autenticar correctamente.
- Incorporar cierre de sesión, usuario actual y permisos por rol en la navegación. Si todavía no se definen permisos específicos, documentar y aplicar una matriz mínima por rol antes de ocultar acciones.
- Asegurar que la pantalla inicial y el estado de sesión no permitan entrar al menú sin autenticación.
- **Dependencia**: inicialización central de DAOs/servicios y provisión de al menos un usuario válido; `database/seed.sql` no crea usuario de prueba.

### Dashboard (`DashboardView`)

- Conectar `DashboardController` con `ReporteService` y las consultas que requieran llegadas/estadías.
- Reemplazar las métricas fijas: ocupación, habitaciones disponibles, reservas activas e ingresos del período.
- Cargar llegadas del día y ocupación por tipo con filas/porcentajes calculados desde datos persistidos.
- Definir claramente el período de ingresos (mes actual) y la fórmula de ocupación; evitar contar habitaciones en limpieza/mantenimiento como disponibles.
- Agregar acción de actualizar y estados de carga, sin datos y error.
- **Dependencias**: consultas de agregación adecuadas en servicios/DAO; la API actual de reportes no cubre todas las tarjetas ni las llegadas del día.

### Huéspedes (`HuespedView`)

- Cargar y refrescar tabla desde `HuespedService.listarTodos`; guardar el ID real en la fila/modelo aunque no se muestre.
- Implementar búsqueda por nombre, apellido o documento y limpiar filtros.
- Hacer que Nuevo abra formulario vacío; Modificar cargue el huésped seleccionado; validar y guardar con `registrar`/`actualizar`.
- Implementar Eliminar solo con una política explícita: la base restringe huéspedes referenciados por reservas y el Service no expone eliminación. Preferir bloquear la acción cuando hay historial o agregar una baja lógica si se incorpora ese campo al modelo.
- Validar selección, documento duplicado, campos obligatorios y errores SQL; confirmar operaciones destructivas si finalmente se habilitan.
- Mostrar columnas nombre, apellido, documento, teléfono y email, y estados de tabla vacía/sin coincidencias.
- **Dependencia**: `HuespedController` está vacío; `HuespedService` no ofrece búsqueda general ni eliminación.

### Habitaciones (`HabitacionView`)

- Cargar habitaciones reales con tipo, capacidad, precio y estado; eliminar selección inicial fija.
- Implementar filtros por número/tipo/estado y refresco de lista.
- Formulario Nuevo/Guardar/Modificar con número, piso, tipo, precio por noche y estado; reemplazar los campos de texto no apropiados con combos y conservar el ID del tipo.
- La vista actualmente mezcla habitación y tipo: el precio/capacidad pertenecen a `TipoHabitacion`, mientras el Service de habitación crea/actualiza habitaciones físicas. Separar la administración de tipos (pantalla o diálogo) o dejar precio/capacidad como datos de solo lectura del tipo seleccionado.
- Habilitar cambios de estado respetando reglas de estadía activa; el servicio actual no valida transiciones que entren en conflicto con reservas.
- No permitir borrado que rompa historial; definir política según reservas asociadas (el FK restringe el borrado).
- **Dependencias**: `HabitacionController` vacío; implementar DAO/Service de tipos para listar y administrar categorías; decisión sobre baja/validación del estado.

### Reservas (`ReservaView` y flujo “Nueva reserva”)

- Consultar lista desde `ReservaService.listarTodos`, incluir ID y huésped/habitación resueltos, con filtros de huésped, estado y período; añadir búsqueda y reinicio de filtros.
- Implementar “Nueva reserva” como diálogo/pantalla con selección o alta rápida de huésped, entrada/salida, cantidad de personas y búsqueda de disponibilidad.
- Mostrar solo habitaciones disponibles para el período/capacidad y presentar tipo, capacidad, precio por noche y total estimado. Confirmar la reserva con resumen antes de guardar.
- Guardar mediante `ReservaService.registrar`; el servicio calcula el total y valida disponibilidad. Refrescar lista tras éxito.
- Implementar acciones por estado: confirmar pendiente, cancelar pendiente/confirmada y consultar detalle. Deshabilitar acciones incompatibles con el estado.
- El botón Modificar no tiene operación equivalente en `ReservaService`; decidir si se permite editar reservas pendientes/confirmadas y definir revalidación de disponibilidad/total antes de añadir API y formulario.
- Mostrar errores de fecha, capacidad, huésped inexistente y conflicto de disponibilidad; indicar estados sin resultados/carga/error.
- **Dependencias**: `ReservaController` vacío; no existe una vista de alta; edición no está soportada. Revisar disponibilidad para que reservas finalizadas no bloqueen búsquedas de fechas pasadas.

### Check-in / Check-out (`CheckInOutView`, `CheckInView`, `CheckOutView`)

- Reemplazar formularios con texto libre y tabla de ejemplo por selector/búsqueda de reserva y lista de huéspedes actualmente alojados.
- Check-in: listar reservas confirmadas elegibles, mostrar huésped, habitación, fechas y estado; confirmar el ingreso y actualizar reserva a `EN_CURSO` y habitación a `OCUPADA` de forma consistente.
- Check-out: elegir estadía en curso, mostrar cuenta y saldo; registrar pagos pendientes si corresponde; validar saldo liquidado según la regla acordada; completar reserva como `FINALIZADA` y habitación como `LIMPIEZA` (o estado operativo definido).
- Actualizar listados y dashboard tras cada operación; pedir confirmación antes de completar acciones.
- Agregar búsqueda por nombre, código de reserva o habitación, y mensajes para no elegibles/ya procesados.
- **Dependencias**: `CheckInController` y `CheckOutController` están vacíos y no existen servicios/operaciones DAO para estas transiciones; definir atomicidad/transacciones y reglas de pagos/salida.

### Pagos (`PagoView`)

- Reemplazar reserva/monto/medio de ejemplo por búsqueda/selección de reserva válida.
- Al seleccionar reserva, cargar total, suma pagada, saldo y pagos previos desde `PagoService`; refrescar al cambiar selección.
- Registrar monto positivo y método (`EFECTIVO`, `TARJETA`, `TRANSFERENCIA`, `OTRO`) mediante `PagoService.registrar`; no aceptar pagos sobre saldo ni para reservas canceladas.
- Tabla con fecha, reserva, huésped, medio y monto; definir si la pantalla muestra todos los pagos o los de la reserva seleccionada (el servicio expone listado por reserva).
- Confirmar resultado, limpiar formulario y actualizar saldo/lista. Aplicar formato decimal consistente con moneda local.
- **Dependencia**: `PagoController` vacío; ampliar consultas si se necesita listado general de pagos.

### Reportes (`ReporteView`)

- Conectar selector, fechas y botones a `ReporteController`; validar período y recargar resultados al Generar.
- Ingresos: usar `calcularIngresos` y presentar total/serie según período. La API existente solo calcula total, por lo que el desglose semanal mostrado hoy requiere una consulta nueva.
- Ocupación: mostrar conteos/tasas por estado y tipo; ampliar el servicio si se requieren porcentajes por tipo o evolución temporal.
- Reservas: presentar volumen por fechas y estado; la API actual permite conteo por fecha de entrada y agrupación total por estado, no desglose temporal completo.
- Exportar el reporte visible a CSV con encabezados y formato legible; manejar errores de escritura.
- Cambiar encabezados/columnas de resultados según tipo de reporte y añadir estados vacíos/error.
- **Dependencia**: `ReporteController` vacío; completar consultas de `ReporteService` de acuerdo con las métricas requeridas por cada reporte.

### Navegación global (`MainView`)

- Mantener una instancia coordinada de servicios/controladores y compartirla con las vistas; evitar crear conexiones por cada pantalla.
- Añadir cerrar sesión, usuario/rol, confirmación al cerrar la aplicación si hay operación activa y gestión central de errores.
- Revisar que todos los módulos tengan pantalla real (no `createModulePage` placeholder), navegación por teclado y estado seleccionado correcto.
- Recargar vistas al entrar o tras operaciones que cambian datos relacionados; definir una estrategia sencilla de refresco para no mostrar datos obsoletos.

## Componentes y criterios comunes de terminado

- Formularios con campos tipados, etiquetas y validación en UI para feedback rápido; la validación definitiva sigue en Service.
- Tablas no editables directamente, selección obligatoria para acciones, IDs ocultos en el modelo y orden coherente de columnas.
- Mensajes claros para éxito, validación, ausencia de datos y fallas de conexión; nunca dejar valores de muestra en pantallas conectadas.
- Operaciones de base de datos fuera del hilo de Swing, controles bloqueados mientras trabajan y refresco en el hilo de UI.
- Fechas como `LocalDate` internamente, formato local al presentar; importes como `BigDecimal`.
- Cada flujo completo debe poder recorrerse desde la interfaz, respetar las reglas del Service y reflejar el resultado al navegar a otras vistas.

## Dependencias transversales a resolver antes de integrar

- Definir un punto de composición de dependencias: conexión, DAO, Service y Controller.
- Establecer cómo se crea el primer usuario ADMIN y retirar cualquier expectativa de credenciales hardcodeadas.
- Acordar la política de baja de huéspedes/habitaciones y edición de reservas dado el historial y las restricciones FK.
- Completar operaciones del ciclo de estadía (confirmación ya existe; check-in, checkout y estado de habitación faltan) con transacciones donde se actualicen varias entidades.
- Añadir las consultas que las vistas necesitan en Service/DAO en vez de filtrar de forma ineficiente o hacer SQL desde Swing.
