package aula.tareas.mapper;

import aula.tareas.entity.TareaEntityXml;
import aula.tareas.modelo.Tarea;

public final class TareaMapperXml {

    private TareaMapperXml() {
    }

    public static TareaEntityXml toEntity(Tarea tarea) {
        TareaEntityXml entidad = new TareaEntityXml();

        entidad.setIdTarea(tarea.identificador());
        entidad.setNombreTarea(tarea.nombre());

        return entidad;
    }

    public static Tarea toDomain(TareaEntityXml entidad) {
        return new Tarea(
                entidad.getIdTarea(),
                entidad.getNombreTarea()
        );
    }
}