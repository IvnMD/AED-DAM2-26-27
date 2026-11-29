package aula.tareas.repository;

import aula.tareas.entity.TareaEntityJdbc;
import aula.tareas.mapper.TareaMapperJdbc;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryJdbc")
public class TareaRepositoryJdbc implements ITareaRepository {

    private final JdbcTemplate jdbc;

    public TareaRepositoryJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Tarea> findAll() {
        String sql = "SELECT id, titulo FROM tareas_jdbc ORDER BY id";

        List<TareaEntityJdbc> entidades = jdbc.query(
                sql,
                (rs, numeroFila) -> new TareaEntityJdbc(
                        rs.getLong("id"),
                        rs.getString("titulo")
                )
        );

        return entidades.stream()
                .map(TareaMapperJdbc::toDomain)
                .toList();
    }

    @Override
    public Optional<Tarea> findById(long id) {
        String sql = "SELECT id, titulo FROM tareas_jdbc WHERE id = ?";

        List<TareaEntityJdbc> entidades = jdbc.query(
                sql,
                (rs, numeroFila) -> new TareaEntityJdbc(
                        rs.getLong("id"),
                        rs.getString("titulo")
                ),
                id
        );

        if (entidades.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(TareaMapperJdbc.toDomain(entidades.get(0)));
    }

    @Override
    public Tarea create(Tarea tarea) {
        String sql = "INSERT INTO tareas_jdbc (titulo) VALUES (?)";

        KeyHolder claves = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement sentencia = connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS
            );

            sentencia.setString(1, tarea.nombre());

            return sentencia;
        }, claves);

        Long idGenerado = claves.getKey().longValue();

        return new Tarea(idGenerado, tarea.nombre());
    }

    @Override
    public Optional<Tarea> update(Tarea tarea) {
        String sql = "UPDATE tareas_jdbc SET titulo = ? WHERE id = ?";

        int filas = jdbc.update(
                sql,
                tarea.nombre(),
                tarea.identificador()
        );

        if (filas == 0) {
            return Optional.empty();
        }

        return Optional.of(tarea);
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM tareas_jdbc WHERE id = ?";

        int filas = jdbc.update(sql, id);

        return filas > 0;
    }
}