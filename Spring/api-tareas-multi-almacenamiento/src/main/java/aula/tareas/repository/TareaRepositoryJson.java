package aula.tareas.repository;

import aula.tareas.entity.TareaEntityJson;
import aula.tareas.mapper.TareaMapperJson;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryJson")
public class TareaRepositoryJson implements ITareaRepository {

    private final Path path;
    private final TareaMapperJson mapper;
    private final JsonMapper jsonMapper;

    @Autowired
    public TareaRepositoryJson(JsonMapper jsonMapper, TareaMapperJson mapper) {
        this(Path.of("data", "tarea.json"), jsonMapper, mapper);
    }

    public TareaRepositoryJson(Path path, JsonMapper jsonMapper, TareaMapperJson mapper) {
        this.path = path;
        this.jsonMapper = jsonMapper;
        this.mapper = mapper;
    }

    @Override
    public synchronized List<Tarea> findAll() {
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }

        try {
            String contenido = Files.readString(path);

            if (contenido.isBlank()) {
                return new ArrayList<>();
            }

            JavaType tipoLista = jsonMapper.getTypeFactory()
                    .constructCollectionType(List.class, TareaEntityJson.class);

            List<TareaEntityJson> entidades = jsonMapper.readValue(contenido, tipoLista);

            List<Tarea> tareas = new ArrayList<>();

            for (TareaEntityJson entidad : entidades) {
                tareas.add(mapper.toDomain(entidad));
            }

            return tareas;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public synchronized Optional<Tarea> findById(long id) {
        for (Tarea tarea : findAll()) {
            if (tarea.identificador() != null && tarea.identificador() == id) {
                return Optional.of(tarea);
            }
        }

        return Optional.empty();
    }

    @Override
    public synchronized Tarea create(Tarea tarea) {
        List<Tarea> tareas = findAll();

        long nuevoId = tareas.stream()
                .map(Tarea::identificador)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L) + 1;

        Tarea tareaNueva = new Tarea(nuevoId, tarea.nombre());

        tareas.add(tareaNueva);
        saveAll(tareas);

        return tareaNueva;
    }

    @Override
    public synchronized Optional<Tarea> update(Tarea tarea) {
        List<Tarea> tareas = findAll();

        for (int i = 0; i < tareas.size(); i++) {
            Tarea actual = tareas.get(i);

            if (actual.identificador() != null
                    && actual.identificador().equals(tarea.identificador())) {

                Tarea tareaActualizada = new Tarea(
                        tarea.identificador(),
                        tarea.nombre()
                );

                tareas.set(i, tareaActualizada);
                saveAll(tareas);

                return Optional.of(tareaActualizada);
            }
        }

        return Optional.empty();
    }

    @Override
    public synchronized boolean delete(long id) {
        List<Tarea> tareas = findAll();

        boolean eliminada = tareas.removeIf(tarea ->
                tarea.identificador() != null && tarea.identificador() == id
        );

        if (eliminada) {
            saveAll(tareas);
        }

        return eliminada;
    }

    private void saveAll(List<Tarea> tareas) {
        try {
            Files.createDirectories(path.getParent());

            List<TareaEntityJson> entidades = new ArrayList<>();

            for (Tarea tarea : tareas) {
                entidades.add(mapper.toEntity(tarea));
            }

            jsonMapper.writeValue(path.toFile(), entidades);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}