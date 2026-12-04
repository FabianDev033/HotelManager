
CREATE DATABASE IF NOT EXISTS hotel_manager
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hotel_manager;

CREATE TABLE IF NOT EXISTS HUESPED (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    documento VARCHAR(30) NOT NULL,
    telefono VARCHAR(30) NULL,
    email VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_huesped_documento UNIQUE (documento),
    CONSTRAINT chk_huesped_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT chk_huesped_apellido CHECK (CHAR_LENGTH(TRIM(apellido)) > 0),
    CONSTRAINT chk_huesped_documento CHECK (CHAR_LENGTH(TRIM(documento)) > 0)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS TIPO_HABITACION (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    capacidad INT UNSIGNED NOT NULL,
    precio_por_noche DECIMAL(10, 2) NOT NULL,
    descripcion VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_tipo_habitacion_nombre UNIQUE (nombre),
    CONSTRAINT chk_tipo_habitacion_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT chk_tipo_habitacion_capacidad CHECK (capacidad > 0),
    CONSTRAINT chk_tipo_habitacion_precio CHECK (precio_por_noche >= 0)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS HABITACION (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    numero INT UNSIGNED NOT NULL,
    piso INT NOT NULL,
    tipo_id INT UNSIGNED NOT NULL,
    estado ENUM('DISPONIBLE', 'OCUPADA', 'MANTENIMIENTO', 'LIMPIEZA') NOT NULL DEFAULT 'DISPONIBLE',
    PRIMARY KEY (id),
    CONSTRAINT uq_habitacion_numero UNIQUE (numero),
    CONSTRAINT chk_habitacion_numero CHECK (numero > 0),
    KEY idx_habitacion_tipo_id (tipo_id),
    CONSTRAINT fk_habitacion_tipo
        FOREIGN KEY (tipo_id) REFERENCES TIPO_HABITACION (id)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS RESERVA (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    huesped_id INT UNSIGNED NOT NULL,
    habitacion_id INT UNSIGNED NOT NULL,
    fecha_entrada DATE NOT NULL,
    fecha_salida DATE NOT NULL,
    cantidad_personas INT UNSIGNED NOT NULL,
    estado ENUM('PENDIENTE', 'CONFIRMADA', 'EN_CURSO', 'FINALIZADA', 'CANCELADA') NOT NULL DEFAULT 'PENDIENTE',
    total DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_reserva_fechas CHECK (fecha_salida > fecha_entrada),
    CONSTRAINT chk_reserva_personas CHECK (cantidad_personas > 0),
    CONSTRAINT chk_reserva_total CHECK (total >= 0),
    KEY idx_reserva_huesped_id (huesped_id),
    KEY idx_reserva_habitacion_fechas (habitacion_id, fecha_entrada, fecha_salida),
    KEY idx_reserva_estado (estado),
    CONSTRAINT fk_reserva_huesped
        FOREIGN KEY (huesped_id) REFERENCES HUESPED (id)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT fk_reserva_habitacion
        FOREIGN KEY (habitacion_id) REFERENCES HABITACION (id)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS PAGO (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    reserva_id INT UNSIGNED NOT NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    monto DECIMAL(10, 2) NOT NULL,
    metodo_pago ENUM('EFECTIVO', 'TARJETA', 'TRANSFERENCIA', 'OTRO') NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_pago_monto CHECK (monto > 0),
    KEY idx_pago_reserva_id (reserva_id),
    KEY idx_pago_fecha (fecha),
    CONSTRAINT fk_pago_reserva
        FOREIGN KEY (reserva_id) REFERENCES RESERVA (id)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS USUARIO (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    rol ENUM('ADMIN', 'RECEPCIONISTA') NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_usuario_username UNIQUE (username),
    CONSTRAINT chk_usuario_username CHECK (CHAR_LENGTH(TRIM(username)) > 0),
    CONSTRAINT chk_usuario_password_hash CHECK (CHAR_LENGTH(TRIM(password_hash)) > 0)
) ENGINE = InnoDB;

USE hotel_manager;

INSERT INTO TIPO_HABITACION (id, nombre, capacidad, precio_por_noche, descripcion) VALUES
    (1, 'Individual', 1, 45000.00, 'Habitación para una persona'),
    (2, 'Doble', 2, 72000.00, 'Habitación para dos personas'),
    (3, 'Familiar', 4, 110000.00, 'Habitación para hasta cuatro personas');

INSERT INTO HABITACION (id, numero, piso, tipo_id, estado) VALUES
    (1, 101, 1, 1, 'DISPONIBLE'),
    (2, 102, 1, 2, 'DISPONIBLE'),
    (3, 201, 2, 3, 'MANTENIMIENTO');

INSERT INTO HUESPED (id, nombre, apellido, documento, telefono, email) VALUES
    (1, 'Ana', 'García', 'DOC-1001', '+54 11 4000-1001', 'ana.garcia@example.test'),
    (2, 'Luis', 'Pérez', 'DOC-1002', '+54 11 4000-1002', 'luis.perez@example.test'),
    (3, 'Marta', 'López', 'DOC-1003', NULL, NULL);

INSERT INTO RESERVA (
    id, huesped_id, habitacion_id, fecha_entrada, fecha_salida,
    cantidad_personas, estado, total
) VALUES
    (1, 1, 1, '2027-01-15', '2027-01-18', 1, 'CONFIRMADA', 135000.00),
    (2, 2, 2, '2027-02-10', '2027-02-12', 2, 'PENDIENTE', 144000.00),
    (3, 3, 1, '2027-03-05', '2027-03-07', 1, 'CANCELADA', 90000.00);

INSERT INTO PAGO (id, reserva_id, fecha, monto, metodo_pago) VALUES
    (1, 1, '2027-01-01 10:30:00', 50000.00, 'TRANSFERENCIA'),
    (2, 1, '2027-01-15 09:00:00', 85000.00, 'TARJETA'),
    (3, 2, '2027-01-20 14:15:00', 30000.00, 'EFECTIVO');

-- No se agrega un usuario de prueba: password_hash debe contener un hash
-- producido por el mecanismo de autenticación que defina la aplicación.
