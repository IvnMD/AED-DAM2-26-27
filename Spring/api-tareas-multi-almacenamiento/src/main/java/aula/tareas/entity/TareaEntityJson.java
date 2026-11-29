package aula.tareas.entity;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.Objects;

public class TareaEntityJson {

    @JsonAlias("id")
    private Long idTarea;

    @JsonAlias("titulo")
    private String nombreTarea;

    public TareaEntityJson() {
    }

    public TareaEntityJson(Long idTarea, String nombreTarea) {
        this.idTarea = idTarea;
        this.nombreTarea = nombreTarea;
    }

    public Long getIdTarea() {
        return idTarea;
    }

    public void setIdTarea(Long idTarea) {
        this.idTarea = idTarea;
    }

    public String getNombreTarea() {
        return nombreTarea;
    }

    public void setNombreTarea(String nombreTarea) {
        this.nombreTarea = nombreTarea;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TareaEntityJson that)) {
            return false;
        }

        return Objects.equals(idTarea, that.idTarea);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTarea);
    }
}