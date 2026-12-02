package ies.puesto.juegos.mapper;

import ies.puesto.juegos.model.ResumenCategoria;
import java.sql.ResultSet;
import java.sql.SQLException;

final class ResumenCategoriaRowMapper{
    public ResumenCategoria mapRow(ResultSet rs) throws SQLException {
       return new ResumenCategoria(
               rs.getString("genero"),
               rs.getLong("genero")
       );

    }
}
