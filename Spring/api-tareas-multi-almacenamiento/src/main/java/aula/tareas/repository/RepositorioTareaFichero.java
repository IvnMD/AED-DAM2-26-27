package aula.tareas.repository;

import aula.tareas.modelo.Tarea;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

abstract class RepositorioTareaFichero implements ITareaRepository {

    abstract List<Tarea> readAll();

    abstract void writeAll(List<Tarea> tareas);

    @Override
    public synchronized List<Tarea> findAll() {
        return readAll();
    }

    @Override
    public synchronized Optional<Tarea> findById(long id) {
        for (Tarea tarea : readAll()) {
            if (tarea.identificador() != null && tarea.identificador() == id) {
                return Optional.of(tarea);
            }
        }

        return Optional.empty();
    }

    @Override
    public synchronized Tarea create(Tarea tarea) {
        List<Tarea> tareas = readAll();

        long nuevoId = tareas.stream()
                .map(Tarea::identificador)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max().orElse(0L) + 1;

        Tarea tareaNueva = new Tarea(nuevoId, tarea.nombre());

        tareas.add(tareaNueva);
        writeAll(tareas);

        return tareaNueva;
    }

    @Override
    public synchronized Optional<Tarea> update(Tarea tarea) {
        List<Tarea> tareas = readAll();

        for (int i = 0; i < tareas.size(); i++) {
            Tarea actual = tareas.get(i);

            if (actual.identificador() != null && actual.identificador().equals(tarea.identificador())) {

                Tarea tareaActualizada = new Tarea(tarea.identificador(), tarea.nombre());

                tareas.set(i, tareaActualizada);
                writeAll(tareas);

                return Optional.of(tareaActualizada);
            }
        }

        return Optional.empty();
    }

    @Override
    public synchronized boolean delete(long id) {
        List<Tarea> tareas = readAll();

        boolean eliminada = tareas.removeIf(tarea -> tarea.identificador() != null && tarea.identificador() == id);

        if (eliminada) {
            writeAll(tareas);
        }

        return eliminada;
    }
}