package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import ies.puesto.juegos.repository.entity.JuegoEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JuegoJdbcRepository implements JuegoRepository {

    private final JdbcTemplate jdbcTemplate;
    private final JuegoRowMapper rowMapper;
    private final JuegoEntityMapper entityMapper;


    public JuegoJdbcRepository(JdbcTemplate jdbcTemplate, JuegoRowMapper rowMapper, JuegoEntityMapper entityMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
        this.entityMapper = entityMapper;
    }


    @Override
    public List<Juego> listar() {
        List<Juego> juegos = new ArrayList<>();
        return jdbcTemplate.query("SELECT id, nombre, precio_centimos, min_jugadores, max_jugadores, duracion_minutos FROM juegos ORDER BY id", rowMapper)
                .stream().map(JuegoEntityMapper::toDomain).toList();

    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Juego crear(NuevoJuego juego) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public boolean actualizar(Juego juego) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public boolean eliminar(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
