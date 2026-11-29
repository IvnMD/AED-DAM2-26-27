package aula.tareas.repository;

import aula.tareas.entity.TareaEntityXml;
import aula.tareas.mapper.TareaMapperXml;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import tools.jackson.dataformat.xml.XmlMapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonRootName;

@Repository
@Qualifier("tareaRepositoryXml")
public class TareaRepositoryXml extends RepositorioTareaFichero {

    private final Path path;
    private final XmlMapper mapper = XmlMapper.builder()
            .defaultUseWrapper(false)
            .build();

    public TareaRepositoryXml() {
        this(Path.of("data", "tarea.xml"));
    }

    public TareaRepositoryXml(Path path) {
        this.path = path;
    }

    @JsonRootName("tareas")
    public static class DocumentoXml {

        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "tarea")
        private List<TareaEntityXml> tareas;

        public DocumentoXml() {
        }

        public DocumentoXml(List<TareaEntityXml> tareas) {
            this.tareas = tareas;
        }

        public List<TareaEntityXml> getTareas() {
            return tareas;
        }

        public void setTareas(List<TareaEntityXml> tareas) {
            this.tareas = tareas;
        }
    }

    @Override
    List<Tarea> readAll() {
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }

        try {
            String contenido = Files.readString(path);

            if (contenido.isBlank()) {
                return new ArrayList<>();
            }

            DocumentoXml documento = mapper.readValue(contenido, DocumentoXml.class);

            List<Tarea> tareas = new ArrayList<>();

            if (documento.getTareas() != null) {
                for (TareaEntityXml entidad : documento.getTareas()) {
                    tareas.add(TareaMapperXml.toDomain(entidad));
                }
            }

            return tareas;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    void writeAll(List<Tarea> tareas) {
        try {
            Files.createDirectories(path.getParent());

            List<TareaEntityXml> entidades = new ArrayList<>();

            for (Tarea tarea : tareas) {
                entidades.add(TareaMapperXml.toEntity(tarea));
            }

            mapper.writeValue(path.toFile(), new DocumentoXml(entidades));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}