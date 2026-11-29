package aula.tareas.controller;

import aula.tareas.api.TareaRequest;
import aula.tareas.api.TareaResponse;
import aula.tareas.mapper.TareaMapperApi;
import aula.tareas.modelo.Tarea;
import aula.tareas.service.ITareaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@Tag(name = "Tareas JDBC", description = "Operaciones CRUD sobre tareas almacenadas en la base de datos mediante JDBC.")
@RestController
@RequestMapping("api/jdbc/tareas")
public class TareaControllerJdbc {

    private final ITareaService servicio;

    public TareaControllerJdbc(@Qualifier("tareaServiceJdbc") ITareaService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar tareas", description = "Devuelve todas las tareas almacenadas en la tabla tareas_jdbc.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente. Puede estar vacío.")})
    @GetMapping
    public List<TareaResponse> listar() {
        return servicio.listar().stream().map(TareaMapperApi::toResponse).toList();
    }

    @Operation(summary = "Buscar una tarea por identificador", description = "Devuelve la tarea cuyo identificador coincide con el indicado en la ruta.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Tarea encontrada."), @ApiResponse(responseCode = "404", description = "No existe una tarea con el identificador indicado.")})
    @GetMapping("/{id}")
    public ResponseEntity<TareaResponse> buscar(@Parameter(description = "Identificador de la tarea", example = "1") @PathVariable long id) {
        return servicio.buscar(id).map(TareaMapperApi::toResponse).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear una tarea", description = "Crea una tarea nueva en la base de datos y devuelve el identificador generado.")
    @ApiResponses(value = {@ApiResponse(responseCode = "201", description = "Tarea creada correctamente. Incluye la cabecera Location."), @ApiResponse(responseCode = "400", description = "El título es nulo, vacío o contiene únicamente espacios.")})
    @PostMapping
    public ResponseEntity<TareaResponse> crear(@Valid @RequestBody TareaRequest request) {
        Tarea tareaCreada = servicio.crear(request);
        TareaResponse respuesta = TareaMapperApi.toResponse(tareaCreada);

        URI location = URI.create("api/jdbc/tareas/" + respuesta.id());

        return ResponseEntity.created(location).body(respuesta);
    }

    @Operation(summary = "Actualizar una tarea", description = "Actualiza el título de la tarea identificada en la ruta.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Tarea actualizada correctamente."), @ApiResponse(responseCode = "400", description = "El título es nulo, vacío o contiene únicamente espacios."), @ApiResponse(responseCode = "404", description = "No existe una tarea con el identificador indicado.")})
    @PutMapping("/{id}")
    public ResponseEntity<TareaResponse> actualizar(@Parameter(description = "Identificador de la tarea", example = "1") @PathVariable long id, @Valid @RequestBody TareaRequest request) {
        return servicio.actualizar(id, request).map(TareaMapperApi::toResponse).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar una tarea", description = "Elimina la tarea identificada en la ruta.")
    @ApiResponses(value = {@ApiResponse(responseCode = "204", description = "Tarea eliminada correctamente. La respuesta no incluye cuerpo."), @ApiResponse(responseCode = "404", description = "No existe una tarea con el identificador indicado.")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@Parameter(description = "Identificador de la tarea", example = "1") @PathVariable long id) {
        boolean eliminada = servicio.eliminar(id);

        if (eliminada) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}