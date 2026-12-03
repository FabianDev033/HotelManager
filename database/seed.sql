-- Ejecutar después de database/schema.sql.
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
