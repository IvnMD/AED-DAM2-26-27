package aula.tareas.mapper;

import aula.tareas.entity.TareaEntityOrm;
import aula.tareas.modelo.Tarea;

public final class TareaMapperOrm {

    private TareaMapperOrm() {
    }

    public static TareaEntityOrm toEntity(Tarea tarea) {
        TareaEntityOrm entidad = new TareaEntityOrm();

        entidad.setIdTarea(tarea.identificador());
        entidad.setNombreTarea(tarea.nombre());

        return entidad;
    }

    public static Tarea toDomain(TareaEntityOrm entidad) {
        return new Tarea(
                entidad.getIdTarea(),
                entidad.getNombreTarea()
        );
    }
}