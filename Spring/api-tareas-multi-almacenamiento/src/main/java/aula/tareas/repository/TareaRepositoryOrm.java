package aula.tareas.repository;

import aula.tareas.entity.TareaEntityOrm;
import aula.tareas.mapper.TareaMapperOrm;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryOrm")
public class TareaRepositoryOrm implements ITareaRepository {

    private final ITareaRepositoryJpa jpa;

    public TareaRepositoryOrm(ITareaRepositoryJpa jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Tarea> findAll() {
        return jpa.findAll()
                .stream()
                .map(TareaMapperOrm::toDomain)
                .toList();
    }

    @Override
    public Optional<Tarea> findById(long id) {
        return jpa.findById(id)
                .map(TareaMapperOrm::toDomain);
    }

    @Override
    public Tarea create(Tarea tarea) {
        TareaEntityOrm entidad = TareaMapperOrm.toEntity(tarea);

        entidad.setIdTarea(null);

        TareaEntityOrm entidadGuardada = jpa.save(entidad);

        return TareaMapperOrm.toDomain(entidadGuardada);
    }

    @Override
    public Optional<Tarea> update(Tarea tarea) {
        return jpa.findById(tarea.identificador())
                .map(entidad -> {
                    entidad.setNombreTarea(tarea.nombre());

                    TareaEntityOrm entidadGuardada = jpa.save(entidad);

                    return TareaMapperOrm.toDomain(entidadGuardada);
                });
    }

    @Override
    public boolean delete(long id) {
        if (!jpa.existsById(id)) {
            return false;
        }

        jpa.deleteById(id);

        return true;
    }
}