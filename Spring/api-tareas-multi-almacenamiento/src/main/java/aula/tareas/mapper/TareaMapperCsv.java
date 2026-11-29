package aula.tareas.mapper;

import aula.tareas.entity.TareaEntityCsv;
import aula.tareas.modelo.Tarea;

public final class TareaMapperCsv {
    private TareaMapperCsv() {
    }

    public static TareaEntityCsv toEntity(Tarea tarea) {
        return new TareaEntityCsv(
                tarea.identificador(),
                tarea.nombre()

//                TareaEntityCsv entidad = new TareaEntityCsv();   Si usasemos el constructor vacio en vez
//                entidad.setIdTarea(tarea.identificador());       de usar el constructor parametrico
//                entidad.setNombreTarea(tarea.nombre());          deberiamos usar esta forma
//                return new TareaEntityCsv();
        );
    }

    public static Tarea toDomain(TareaEntityCsv entity) {
        return new Tarea(
                entity.getIdTarea(),
                entity.getNombreTarea()
        );

    }
}
