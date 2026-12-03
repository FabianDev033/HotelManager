-- Esquema inicial de HotelManager. Requiere MySQL 8.0.16 o posterior
-- para que las restricciones CHECK sean aplicadas por el motor.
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

-- La ausencia de reservas con fechas superpuestas, la capacidad y los totales
-- derivados requieren validaciones transaccionales de la capa Service.
