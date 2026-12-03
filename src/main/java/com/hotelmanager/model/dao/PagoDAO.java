package com.hotelmanager.model.dao;

import com.hotelmanager.model.entity.Pago;
import com.hotelmanager.model.enums.MetodoPago;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class PagoDAO extends AbstractDAO<Pago> {

    private static final String TABLE_NAME = "PAGO";

    private static final String INSERT_SQL = """
            INSERT INTO PAGO (reserva_id, fecha, monto, metodo_pago)
            VALUES (?, ?, ?, ?)
            """;

    private static final String UPDATE_SQL = """
            UPDATE PAGO
            SET reserva_id = ?, fecha = ?, monto = ?, metodo_pago = ?
            WHERE id = ?
            """;

    @Override
    protected String getTableName() {
        return TABLE_NAME;
    }

    @Override
    protected String getInsertSql() {
        return INSERT_SQL;
    }

    @Override
    protected String getUpdateSql() {
        return UPDATE_SQL;
    }

    @Override
    protected Pago mapResultSet(ResultSet resultSet) throws SQLException {
        Pago pago = new Pago();
        pago.setId(resultSet.getLong("id"));
        pago.setReservaId(resultSet.getLong("reserva_id"));

        Timestamp fecha = resultSet.getTimestamp("fecha");
        pago.setFecha(fecha == null ? null : fecha.toLocalDateTime());

        pago.setMonto(resultSet.getBigDecimal("monto"));
        pago.setMetodoPago(MetodoPago.valueOf(resultSet.getString("metodo_pago")));
        return pago;
    }

    @Override
    protected void setInsertParameters(PreparedStatement statement, Pago pago)
            throws SQLException {
        statement.setLong(1, pago.getReservaId());
        statement.setTimestamp(2, Timestamp.valueOf(pago.getFecha()));
        statement.setBigDecimal(3, pago.getMonto());
        statement.setString(4, pago.getMetodoPago().name());
    }

    @Override
    protected void setUpdateParameters(PreparedStatement statement, Pago pago)
            throws SQLException {
        statement.setLong(1, pago.getReservaId());
        statement.setTimestamp(2, Timestamp.valueOf(pago.getFecha()));
        statement.setBigDecimal(3, pago.getMonto());
        statement.setString(4, pago.getMetodoPago().name());
        statement.setLong(5, pago.getId());
    }

    @Override
    protected void setId(Pago pago, Long id) {
        pago.setId(id);
    }
}
