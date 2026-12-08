package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.mapper.ResumenCategoriaRowMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class JuegoJdbcRepository implements JuegoRepository {

    private static final String SELECT =
            "SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos ";

    private static final String INSERT =
            "INSERT INTO juegos (nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

    private final JdbcTemplate jdbcTemplate;
    private final JuegoRowMapper rowMapper = new JuegoRowMapper();
    private final ResumenCategoriaRowMapper resumenRowMapper = new ResumenCategoriaRowMapper();

    public JuegoJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private List<Juego> consultar(String sql, Object... args) {
        return jdbcTemplate.query(sql, rowMapper, args)
                .stream()
                .map(JuegoEntityMapper::toDomain)
                .toList();
    }


    @Override
    public List<Juego> listar() {
        return consultar(SELECT + "ORDER BY id");
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        return consultar(SELECT + "WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public Juego crear(NuevoJuego juego) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, juego.titulo());
            ps.setString(2, juego.genero());
            ps.setInt(3, juego.costeEnCentimos());
            ps.setInt(4, juego.jugadoresMinimos());
            ps.setInt(5, juego.jugadoresMaximos());
            ps.setInt(6, juego.minutosDePartida());
            return ps;
        }, keyHolder);

        long id = keyHolder.getKey().longValue();
        return new Juego(id, juego.titulo(), juego.genero(), juego.costeEnCentimos(),
                juego.jugadoresMinimos(), juego.jugadoresMaximos(), juego.minutosDePartida());
    }

    @Override
    public boolean actualizar(Juego juego) {
        int filas = jdbcTemplate.update(
                "UPDATE juegos SET nombre = ?, categoria = ?, precio_centimos = ?, "
                        + "min_jugadores = ?, max_jugadores = ?, duracion_minutos = ? WHERE id = ?",
                juego.getTitulo(), juego.getGenero(), juego.getCosteEnCentimos(),
                juego.getJugadoresMinimos(), juego.getJugadoresMaximos(),
                juego.getMinutosDePartida(), juego.getIdentificador());
        return filas == 1;
    }

    @Override
    public boolean eliminar(long id) {
        return jdbcTemplate.update("DELETE FROM juegos WHERE id = ?", id) == 1;
    }


    @Override
    public List<Juego> buscarPorNombre(String texto) {
        return consultar(SELECT + "WHERE nombre LIKE '%' || ? || '%' ORDER BY nombre, id", texto);
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        return consultar(SELECT + "WHERE precio_centimos BETWEEN ? AND ? AND duracion_minutos <= ? "
                + "ORDER BY precio_centimos, id", desde, hasta, maxMinutos);
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        return consultar(SELECT + "WHERE min_jugadores <= ? AND max_jugadores >= ? "
                + "ORDER BY duracion_minutos, id", jugadores, jugadores);
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        return consultar(SELECT + "WHERE categoria = ? ORDER BY duracion_minutos, id LIMIT 1", categoria)
                .stream().findFirst();
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        return jdbcTemplate.query(
                "SELECT categoria, COUNT(*) AS total_juegos FROM juegos "
                        + "GROUP BY categoria HAVING COUNT(*) >= ? "
                        + "ORDER BY total_juegos DESC, categoria ASC",
                resumenRowMapper, minimo);
    }
}