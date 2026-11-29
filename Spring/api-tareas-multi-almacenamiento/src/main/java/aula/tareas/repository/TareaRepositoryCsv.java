package aula.tareas.repository;

import aula.tareas.entity.TareaEntityCsv;
import aula.tareas.mapper.TareaMapperCsv;
import aula.tareas.modelo.Tarea;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.apache.commons.csv.CSVFormat;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryCsv")
public class TareaRepositoryCsv implements ITareaRepository {
    private final Path path;

    public TareaRepositoryCsv() {
        this(Path.of("data", "tarea.csv"));
    }

    public TareaRepositoryCsv(Path path) {
        this.path = path;
    }

    private static final CSVFormat ENTRADA = CSVFormat.DEFAULT.builder()
            .setHeader().setSkipHeaderRecord(true).get();
    private static final CSVFormat SALIDA = CSVFormat.DEFAULT.builder()
            .setHeader("id", "titulo").get();

    @Override
    public synchronized List<Tarea> findAll() {
        List<Tarea> tareas = new ArrayList<>();

        if (!Files.exists(path)) {
            return tareas;
        }


        try (BufferedReader reader = Files.newBufferedReader(path);
             CSVParser parser = ENTRADA.parse(reader)) {
            for (CSVRecord registro : parser) {
                String idTexto = registro.get("id");
                String titulo = registro.get("titulo");
                TareaEntityCsv entidad = new TareaEntityCsv();
                entidad.setIdTarea(Long.valueOf(idTexto));
                entidad.setNombreTarea(titulo);
                Tarea tarea = TareaMapperCsv.toDomain(entidad);
                tareas.add(tarea);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        return tareas;
    }

    @Override
    public synchronized Optional<Tarea> findById(long id) {
            if (!Files.exists(path)) {
                return Optional.empty();
            }

            try (BufferedReader reader = Files.newBufferedReader(path);
                 CSVParser parser = ENTRADA.parse(reader)) {

                for (CSVRecord registro : parser) {
                    TareaEntityCsv entidad = new TareaEntityCsv();
                    entidad.setIdTarea(Long.valueOf(registro.get("id")));
                    entidad.setNombreTarea(registro.get("titulo"));

                    if (entidad.getIdTarea() == id) {
                        return Optional.of(TareaMapperCsv.toDomain(entidad));
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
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

        boolean eliminada = tareas.removeIf(tarea -> tarea.identificador() != null && tarea.identificador() == id);

        if (eliminada) {
            saveAll(tareas);
        }

        return eliminada;
    }

    private void saveAll(List<Tarea> tareas) {
        try {
            Files.createDirectories(path.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(path);
                 CSVPrinter printer = new CSVPrinter(writer, SALIDA)) {
                for (Tarea tarea : tareas) {
                    TareaEntityCsv entidad = TareaMapperCsv.toEntity(tarea);

                    printer.printRecord(
                            entidad.getIdTarea(),
                            entidad.getNombreTarea()
                    );
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
