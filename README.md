# Hotel Manager

Aplicación de escritorio para la gestión de un hotel, desarrollada en Java Swing y organizada con Maven.

## Requisitos

- JDK 17 o superior
- Maven 3.8 o superior

## Ejecutar

Desde la raíz del proyecto:

```bash
mvn clean compile exec:java
```

La interfaz inicial incluye navegación para Inicio, Huéspedes, Habitaciones, Reservas, Pagos y Reportes. Los módulos son pantallas de inicio para implementar más adelante.

## Estructura

- `model/entity`: entidades del dominio
- `model/dao`: acceso a datos
- `view`: ventanas y componentes Swing
- `controller`: coordinación entre vistas y servicios
- `service`: reglas de negocio
- `config`: configuración, incluida la futura conexión a base de datos
- `src/main/resources`: recursos e inicialización SQL
- `src/test/java`: ubicación de pruebas
