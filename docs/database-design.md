# Hotel Manager — Diseño de base de datos

## 1. Entidades

### HUESPED

Almacena los datos personales y de contacto de los huéspedes.

| Atributo | Tipo sugerido | Restricciones |
|---|---|---|
| id | INT | PRIMARY KEY, AUTO_INCREMENT |
| nombre | VARCHAR(100) | NOT NULL |
| apellido | VARCHAR(100) | NOT NULL |
| documento | VARCHAR(30) | NOT NULL, UNIQUE |
| telefono | VARCHAR(30) | |
| email | VARCHAR(150) | |

### TIPO_HABITACION

Define las categorías de habitaciones y sus características.

| Atributo | Tipo sugerido | Restricciones |
|---|---|---|
| id | INT | PRIMARY KEY, AUTO_INCREMENT |
| nombre | VARCHAR(50) | NOT NULL, UNIQUE |
| capacidad | INT | NOT NULL, CHECK (capacidad > 0) |
| precio_por_noche | DECIMAL(10,2) | NOT NULL, CHECK (precio_por_noche >= 0) |
| descripcion | VARCHAR(255) | |

### HABITACION

Almacena las habitaciones físicas del hotel.

| Atributo | Tipo sugerido | Restricciones |
|---|---|---|
| id | INT | PRIMARY KEY, AUTO_INCREMENT |
| numero | INT | NOT NULL, UNIQUE |
| piso | INT | NOT NULL |
| tipo_id | INT | NOT NULL, FOREIGN KEY → TIPO_HABITACION(id) |
| estado | VARCHAR(30) | NOT NULL |

### RESERVA

Registra las reservas realizadas por los huéspedes.

| Atributo | Tipo sugerido | Restricciones |
|---|---|---|
| id | INT | PRIMARY KEY, AUTO_INCREMENT |
| huesped_id | INT | NOT NULL, FOREIGN KEY → HUESPED(id) |
| habitacion_id | INT | NOT NULL, FOREIGN KEY → HABITACION(id) |
| fecha_entrada | DATE | NOT NULL |
| fecha_salida | DATE | NOT NULL |
| cantidad_personas | INT | NOT NULL, CHECK (cantidad_personas > 0) |
| estado | VARCHAR(30) | NOT NULL |
| total | DECIMAL(10,2) | NOT NULL, CHECK (total >= 0) |

### PAGO

Registra los pagos asociados a las reservas.

| Atributo | Tipo sugerido | Restricciones |
|---|---|---|
| id | INT | PRIMARY KEY, AUTO_INCREMENT |
| reserva_id | INT | NOT NULL, FOREIGN KEY → RESERVA(id) |
| fecha | DATETIME | NOT NULL |
| monto | DECIMAL(10,2) | NOT NULL, CHECK (monto > 0) |
| metodo_pago | VARCHAR(30) | NOT NULL |

### USUARIO

Almacena las credenciales y los roles de los usuarios del sistema.

| Atributo | Tipo sugerido | Restricciones |
|---|---|---|
| id | INT | PRIMARY KEY, AUTO_INCREMENT |
| username | VARCHAR(50) | NOT NULL, UNIQUE |
| password_hash | VARCHAR(255) | NOT NULL |
| rol | VARCHAR(30) | NOT NULL |

---

## 2. Relaciones y cardinalidades

| Entidad origen | Entidad destino | Cardinalidad | Descripción |
|---|---|---|---|
| HUESPED | RESERVA | 1:N | Un huésped puede realizar varias reservas. Cada reserva pertenece a un huésped. |
| HABITACION | RESERVA | 1:N | Una habitación puede tener varias reservas a lo largo del tiempo. Cada reserva corresponde a una habitación. |
| TIPO_HABITACION | HABITACION | 1:N | Un tipo de habitación puede estar asociado a varias habitaciones físicas. |
| RESERVA | PAGO | 1:N | Una reserva puede tener varios pagos. Cada pago pertenece a una reserva. |

### Representación simplificada

```text
HUESPED (1) ───────── (N) RESERVA
HABITACION (1) ────── (N) RESERVA
TIPO_HABITACION (1) ─ (N) HABITACION
RESERVA (1) ───────── (N) PAGO
```

USUARIO funciona de manera independiente en el modelo actual.

---

## 3. Restricciones de integridad

### 3.1. Claves primarias (PRIMARY KEY)

Cada entidad posee un identificador único:

- HUESPED.id
- TIPO_HABITACION.id
- HABITACION.id
- RESERVA.id
- PAGO.id
- USUARIO.id

### 3.2. Claves foráneas (FOREIGN KEY)

Garantizan la integridad referencial entre entidades:

- HABITACION.tipo_id → TIPO_HABITACION.id
- RESERVA.huesped_id → HUESPED.id
- RESERVA.habitacion_id → HABITACION.id
- PAGO.reserva_id → RESERVA.id

### 3.3. Restricciones UNIQUE

Evitan valores duplicados en campos que deben ser únicos:

- HUESPED.documento
- HABITACION.numero
- TIPO_HABITACION.nombre
- USUARIO.username

### 3.4. Restricciones CHECK

Validan condiciones sobre los valores almacenados:

- TIPO_HABITACION.capacidad > 0
- TIPO_HABITACION.precio_por_noche >= 0
- RESERVA.cantidad_personas > 0
- RESERVA.total >= 0
- PAGO.monto > 0
- RESERVA.fecha_salida > RESERVA.fecha_entrada

### 3.5. Restricciones NOT NULL

Los campos obligatorios no pueden almacenar valores nulos. Se indican en las definiciones de cada entidad.

---

## 4. Estados del sistema

Se proponen los siguientes estados para mantener un comportamiento consistente.

### Estado de HABITACION

| Estado | Descripción |
|---|---|
| DISPONIBLE | La habitación puede reservarse. |
| OCUPADA | Actualmente tiene un huésped alojado. |
| MANTENIMIENTO | No puede reservarse por estar fuera de servicio. |
| LIMPIEZA | Está pendiente de limpieza después de una estadía. |

### Estado de RESERVA

| Estado | Descripción |
|---|---|
| PENDIENTE | Reserva creada, todavía no confirmada. |
| CONFIRMADA | Reserva aprobada, pendiente de ingreso. |
| EN_CURSO | El huésped realizó el check-in. |
| FINALIZADA | El huésped realizó el check-out. |
| CANCELADA | Reserva cancelada. |

---

## 5. Reglas de negocio

Estas reglas deben implementarse principalmente en la capa Service de la aplicación. Algunas también pueden reforzarse mediante restricciones de la base de datos.

| Regla | Comportamiento esperado |
|---|---|
| Disponibilidad | No permitir reservas superpuestas para una misma habitación. |
| Fechas | La fecha de salida debe ser posterior a la fecha de entrada. |
| Capacidad | La cantidad de personas no puede superar la capacidad de la habitación. |
| Check-in | Solo permitirlo en reservas confirmadas. |
| Check-out | Solo permitirlo en reservas cuyo huésped ya ingresó. |
| Pagos | No aceptar montos menores o iguales a cero. |
| Habitaciones | No permitir reservar habitaciones en mantenimiento. |
| Cancelación | No permitir cancelar reservas finalizadas. |
| Total | Calcular el total según el precio por noche y la cantidad de noches. |
| Pagos acumulados | Permitir varios pagos por reserva y calcular el saldo pendiente. |

### Validación de reservas superpuestas

Para una habitación determinada, una nueva reserva no debe coincidir con otra reserva activa.

Se considera que existe superposición cuando:

```text
nueva_fecha_entrada < reserva_existente.fecha_salida
AND
nueva_fecha_salida > reserva_existente.fecha_entrada
```

Las reservas canceladas y finalizadas no deben bloquear fechas futuras. Se deben considerar los estados que efectivamente ocupan o reservan la habitación.

Se utiliza este criterio para permitir que una reserva comience el mismo día en que termina otra.

### Cálculo del total

```text
cantidad_noches = fecha_salida - fecha_entrada

total = cantidad_noches * precio_por_noche
```

El precio aplicado debe conservarse en el total de la reserva aunque posteriormente cambie el precio de la categoría.

---

## 6. Consideraciones de implementación

- Utilizar `DECIMAL(10,2)` para importes monetarios, evitando tipos de punto flotante.
- Almacenar contraseñas mediante un algoritmo seguro de hashing, nunca en texto plano.
- Validar las reglas de negocio en la capa Service antes de guardar los datos.
- Utilizar transacciones para operaciones que involucren varios cambios relacionados.
- Evitar eliminar físicamente huéspedes, habitaciones o reservas que tengan registros históricos asociados.
- Definir políticas de eliminación de claves foráneas, preferentemente `RESTRICT` para preservar la información histórica.
- La comprobación de disponibilidad debe ejecutarse de forma segura ante operaciones concurrentes para evitar que dos usuarios reserven la misma habitación para el mismo período.

---

## 7. Alcance del modelo

El modelo contempla:

- Gestión de huéspedes.
- Gestión de tipos de habitación y habitaciones físicas.
- Gestión de reservas.
- Control de disponibilidad.
- Check-in y check-out.
- Registro de pagos parciales o totales.
- Gestión de usuarios y roles.

No se incluyen inicialmente servicios adicionales, consumos, facturación fiscal ni gestión de empleados. Podrán incorporarse como extensiones si el alcance del proyecto lo permite.