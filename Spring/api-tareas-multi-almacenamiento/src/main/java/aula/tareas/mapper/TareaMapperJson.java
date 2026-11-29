package aula.tareas.mapper;

import aula.tareas.entity.TareaEntityJson;
import aula.tareas.modelo.Tarea;
import org.springframework.stereotype.Component;

@Component("tareaMapperJson")
public final class TareaMapperJson {

    private TareaMapperJson() {
    }

    public TareaEntityJson toEntity(Tarea tarea) {
        TareaEntityJson entidad = new TareaEntityJson();

        entidad.setIdTarea(tarea.identificador());
        entidad.setNombreTarea(tarea.nombre());

        return entidad;
    }

    public Tarea toDomain(TareaEntityJson entidad) {
        return new Tarea(
                entidad.getIdTarea(),
                entidad.getNombreTarea()
        );
    }
}