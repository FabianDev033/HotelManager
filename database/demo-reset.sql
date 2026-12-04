-- Reinicia únicamente los datos operativos de la demo.
-- Conserva usuarios de acceso, tipos de habitación y habitaciones.
-- Ejecutar sobre hotel_manager cuando se quiera preparar nuevamente la demo.

START TRANSACTION;

DELETE FROM PAGO;
DELETE FROM RESERVA;
DELETE FROM HUESPED;

-- Las habitaciones que quedaron ocupadas o en limpieza se liberan al borrar
-- las estadías de demo. El estado MANTENIMIENTO se conserva.
UPDATE HABITACION
SET estado = 'DISPONIBLE'
WHERE estado IN ('OCUPADA', 'LIMPIEZA');

INSERT INTO HUESPED (nombre, apellido, documento, telefono, email) VALUES
    ('Valentina', 'Ríos', 'DEMO-1001', '+54 11 5555-0101', 'valentina.rios@example.test'),
    ('Tomás', 'Benítez', 'DEMO-1002', '+54 11 5555-0102', 'tomas.benitez@example.test'),
    ('Camila', 'Acosta', 'DEMO-1003', '+54 11 5555-0103', 'camila.acosta@example.test'),
    ('Lucía', 'Ferraro', 'DEMO-1004', '+54 11 5555-0104', 'lucia.ferraro@example.test');

-- Llegada de hoy para poder mostrar el check-in durante la presentación.
INSERT INTO RESERVA (
    huesped_id, habitacion_id, fecha_entrada, fecha_salida,
    cantidad_personas, estado, total
)
SELECT h.id, r.id, CURRENT_DATE(), DATE_ADD(CURRENT_DATE(), INTERVAL 2 DAY),
       2, 'CONFIRMADA', t.precio_por_noche * 2
FROM HUESPED h
JOIN HABITACION r ON r.numero = 102
JOIN TIPO_HABITACION t ON t.id = r.tipo_id
WHERE h.documento = 'DEMO-1001';

-- Reserva futura pendiente para mostrar el listado y su confirmación.
INSERT INTO RESERVA (
    huesped_id, habitacion_id, fecha_entrada, fecha_salida,
    cantidad_personas, estado, total
)
SELECT h.id, r.id, DATE_ADD(CURRENT_DATE(), INTERVAL 6 DAY),
       DATE_ADD(CURRENT_DATE(), INTERVAL 8 DAY), 2, 'PENDIENTE',
       t.precio_por_noche * 2
FROM HUESPED h
JOIN HABITACION r ON r.numero = 201
JOIN TIPO_HABITACION t ON t.id = r.tipo_id
WHERE h.documento = 'DEMO-1002';

-- Estadía finalizada reciente para que Reportes tenga actividad.
INSERT INTO RESERVA (
    huesped_id, habitacion_id, fecha_entrada, fecha_salida,
    cantidad_personas, estado, total
)
SELECT h.id, r.id, DATE_SUB(CURRENT_DATE(), INTERVAL 3 DAY),
       DATE_SUB(CURRENT_DATE(), INTERVAL 2 DAY), 1, 'FINALIZADA',
       t.precio_por_noche
FROM HUESPED h
JOIN HABITACION r ON r.numero = 204
JOIN TIPO_HABITACION t ON t.id = r.tipo_id
WHERE h.documento = 'DEMO-1003';

INSERT INTO PAGO (reserva_id, fecha, monto, metodo_pago)
SELECT r.id, CURRENT_TIMESTAMP(), 50000.00, 'TRANSFERENCIA'
FROM RESERVA r
JOIN HUESPED h ON h.id = r.huesped_id
WHERE h.documento = 'DEMO-1001';

INSERT INTO PAGO (reserva_id, fecha, monto, metodo_pago)
SELECT r.id, CURRENT_TIMESTAMP(), r.total, 'TARJETA'
FROM RESERVA r
JOIN HUESPED h ON h.id = r.huesped_id
WHERE h.documento = 'DEMO-1003';

COMMIT;
