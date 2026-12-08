package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.JuegoEntity;
import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository("juegoJdbcRepository")
public class JuegoJdbcRepository implements IJuegoRepository {

    private final JdbcTemplate jdbc;
    private final JuegoRowMapper rowMapper;
    public JuegoJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.rowMapper = new JuegoRowMapper();
    }


    @Override
    public List<Juego> listar() {
        String sql = "select id, nombre, categoria, precio_centimos, min_jugadores," +
                "max_jugadores, duracion_minutos from juegos ORDER BY id ASC";
        return jdbc.query(sql, rowMapper).stream().map(JuegoEntityMapper::toDomain).toList();
//        List<JuegoEntity> listEtity = jdbc.query(sql,rowMapper).stream().toList();  EQUIVALE A LO DE ARRIBA
//        List<Juego> lista = new ArrayList<>();
//        for (JuegoEntity entity : listEtity) {
//            lista.add(JuegoEntityMapper.toDomain(entity));
//        }
//        return lista;

    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
//        List<Juego> listJuego = listar();
//        for (Juego juego:listJuego) {
//            if (juego.getIdentificador() == id) {
//                return Optional.of(juego);
//            }
//        }
//        return Optional.empty();

        String sql = "select id, nombre, categoria, precio_centimos, min_jugadores," +
                "max_jugadores, duracion_minutos from juegos WHERE id = ?";
        return jdbc.query(sql, rowMapper, id).stream().map(JuegoEntityMapper::toDomain).findFirst();

    }

    @Override
    public long crear(DatosJuego datos) {
        String sql = "INSERT INTO juegos(nombre, categoria, precio_centimos, min_jugadores," +
                "max_jugadores, duracion_minutos) VALUES (?, ?, ?, ?, ?, ?) RETURNING id;";

        return jdbc.queryForObject(sql, Long.class, datos.nombreSolicitado(), datos.categoriaSolicitada(),
                datos.precioSolicitado(), datos.minJugadoresSolicitado(), datos.maxJugadoresSolicitado(),
                datos.duracionSolicitada());

    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        String sql = "UPDATE juegos SET nombre = ?, categoria = ?, precio_centimos = ?, " +
                "min_jugadores = ?, max_jugadores = ?, duracion_minutos = ? WHERE id = ?";

        if (jdbc.update(sql, datos.nombreSolicitado(), datos.categoriaSolicitada(), datos.precioSolicitado(),
                datos.minJugadoresSolicitado(), datos.maxJugadoresSolicitado(), datos.duracionSolicitada(), id) == 0)
        {
            return Optional.empty();
        }

        return buscarPorId(id);
    }

    @Override
    public boolean eliminar(long id) {
        String sql = "DELETE FROM juegos WHERE id = ?";
//        int valor =  jdbc.update(sql, id);
//        if (valor == 0) {
//            return false;
//        }
//        return true;
        return jdbc.update(sql, id) == 1;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }

        String textoBuscar = "%" + texto.trim() + "%";
        String sql = "SELECT id, nombre, categoria, precio_centimos, min_jugadores, " +
                "max_jugadores, duracion_minutos FROM juegos WHERE LOWER(nombre) LIKE LOWER(?) ORDER BY id ASC";

        return jdbc.query(sql, rowMapper, textoBuscar).stream().map(JuegoEntityMapper::toDomain).toList();
    }

    @Override
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        String sql = "SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, "+
                "duracion_minutos FROM juegos WHERE LOWER(categoria) LIKE LOWER(?) AND max_duracion <= ? ORDER BY id ASC)";
        return jdbc.query(sql, rowMapper).stream().map(JuegoEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        String sql = "SELECT id, nombre, categoria, precio_centimos, min_jugadores," +
                "max_jugadores, duracion_minutos from juegos WHERE ? BETWEEN min_jugadores AND max_jugadores" +
                "AND duracion_minutos <= ? ORDER BY precio_centimos, id";
        return jdbc.query(sql, rowMapper).stream().map(JuegoEntityMapper::toDomain).findFirst();
    }
}
