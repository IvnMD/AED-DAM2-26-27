package ies.puesto.juegos.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.repository.entity.JuegoEntity;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;


public final class JuegoRowMapper implements RowMapper<Juego> {

//    public JuegoEntity mapRow(ResultSet rs) {
//        try {
//            return new JuegoEntity(
//                    rs.getLong("idFila"),
//                    rs.getString("nombreFila"),
//                    rs.getString("categoriaFila"),
//                    rs.getInt("precioFila"),
//                    rs.getInt("minJugadoresFila"),
//                    rs.getInt("maxJugadoresFila"),
//                    rs.getInt("duracionFila")
//            );
//        } catch (SQLException e) {
//            throw new RuntimeException("Error al mapear el juego", e);
//        }
//    }

    /**
     * Implementations must implement this method to map each row of data in the
     * {@code ResultSet}. This method should not call {@code next()} on the
     * {@code ResultSet}; it is only supposed to map values of the current row.
     *
     * @param rs     the {@code ResultSet} to map (pre-initialized for the current row)
     * @param rowNum the number of the current row
     * @return the result object for the current row (may be {@code null})
     * @throws SQLException if an SQLException is encountered while getting
     *                      column values (that is, there's no need to catch SQLException)
     */
    @Override
    public Juego mapRow(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new Juego(
                    rs.getLong("idFila"),
                    rs.getString("nombreFila"),
                    rs.getString("categoriaFila"),
                    rs.getInt("precioFila"),
                    rs.getInt("minJugadoresFila"),
                    rs.getInt("maxJugadoresFila"),
                    rs.getInt("duracionFila")
            );
        } catch (SQLException e) {
            throw new RuntimeException("Error al mapear el juego", e);
        }
    }
}
