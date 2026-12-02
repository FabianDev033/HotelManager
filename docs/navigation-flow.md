# Hotel Manager — Flujo de navegación

## 1. Objetivo

Definir la navegación entre las distintas interfaces del sistema Hotel Manager, estableciendo cómo el usuario accede a las funcionalidades principales.

## 2. Flujo general

```text
                    ┌──────────────┐
                    │    LOGIN     │
                    └──────┬───────┘
                           │
                    Autenticación válida
                           │
                           ▼
                 ┌──────────────────┐
                 │   MENÚ PRINCIPAL │
                 │    (MainView)    │
                 └────────┬─────────┘
                          │
       ┌──────────┬───────┼────────┬───────────┐
       │          │       │        │           │
       ▼          ▼       ▼        ▼           ▼
   Dashboard  Huéspedes Habitaciones Reservas  Reportes
                                  │
                                  ▼
                            Disponibilidad
                                  │
                                  ▼
                             Crear reserva

                 Desde el menú principal:
                          │
                   ┌──────┴──────┐
                   ▼             ▼
                Check-in     Check-out
                                  │
                                  ▼
                            Registrar pagos
```

## 3. Módulos de navegación

| Módulo | Funcionalidades |
|---|---|
| Login | Autenticación de usuarios. |
| Dashboard | Resumen de ocupación, habitaciones disponibles, reservas activas e ingresos. |
| Huéspedes | Listar, registrar, modificar, eliminar y buscar huéspedes. |
| Habitaciones | Consultar y gestionar habitaciones y sus tipos. |
| Reservas | Consultar disponibilidad, crear, modificar y cancelar reservas. |
| Check-in | Registrar el ingreso de huéspedes con reservas confirmadas. |
| Check-out | Registrar la salida del huésped y gestionar los pagos pendientes. |
| Reportes | Consultar información de ingresos, ocupación y reservas. |

## 4. Reglas de navegación

- El usuario debe autenticarse para acceder al menú principal.
- Una autenticación incorrecta mantiene al usuario en la pantalla de Login.
- El menú principal permite acceder a los módulos habilitados.
- Las operaciones de cada módulo se realizan dentro de su sección correspondiente.
- La opción de cerrar sesión devuelve al usuario a la pantalla de Login.
- Cerrar la aplicación finaliza la sesión actual.

## 5. Flujo principal de trabajo

El recorrido operativo principal del sistema es:

1. Iniciar sesión.
2. Registrar un huésped o buscar uno existente.
3. Consultar disponibilidad de habitaciones.
4. Crear una reserva.
5. Realizar el check-in cuando el huésped ingresa.
6. Registrar pagos durante la estadía o al finalizarla.
7. Realizar el check-out.
8. Liberar la habitación para su posterior limpieza.

## 6. Consideraciones de implementación

- Las vistas se implementarán utilizando Java Swing.
- Los controladores gestionarán las interacciones y eventos de navegación.
- La navegación no debe contener lógica de negocio ni consultas SQL.
- Las operaciones deben delegarse a la capa Service.
- El acceso a los módulos debe mantenerse coherente con los permisos del usuario autenticado.