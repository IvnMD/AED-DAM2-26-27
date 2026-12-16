package ies.puesto.talleres.controller;

import ies.puesto.talleres.api.TallerRequest;
import ies.puesto.talleres.api.TallerResponse;
import ies.puesto.talleres.mapper.TallerApiMapper;
import ies.puesto.talleres.model.Taller;
import ies.puesto.talleres.service.ITallerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/v1/talleres")
@Tag(name = "Talleres", description = "Catálogo de talleres culturales")
public class TallerJpaController {

    private final ITallerService service;

    public TallerJpaController(ITallerService service) {
        this.service = service;
    }

    @Operation(summary = "Listar talleres",
            description = "Devuelve todos los talleres ordenados por ID ascendente; lista vacía si no hay ninguno.")
    @ApiResponse(responseCode = "200", description = "Lista de talleres")
    @GetMapping
    public List<TallerResponse> listar() {
        return service.listar().stream().map(TallerApiMapper::toApi).toList();
    }

    @Operation(summary = "Consultar taller por ID")
    @ApiResponse(responseCode = "200", description = "Taller encontrado")
    @ApiResponse(responseCode = "400", description = "ID inválido", content = @Content)
    @ApiResponse(responseCode = "404", description = "El taller no existe", content = @Content)
    @GetMapping("/{id}")
    public ResponseEntity<TallerResponse> buscarPorId(
            @Parameter(description = "Identificador positivo del taller") @PathVariable("id") @Positive long id) {
        return service.buscarPorId(id)
                .map(taller -> ResponseEntity.ok(TallerApiMapper.toApi(taller)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear taller",
            description = "Guarda un taller nuevo y devuelve el taller con su ID generado.")
    @ApiResponse(responseCode = "201", description = "Taller creado")
    @ApiResponse(responseCode = "400", description = "Cuerpo inválido", content = @Content)
    @PostMapping
    public ResponseEntity<TallerResponse> crear(@Valid @RequestBody TallerRequest request) {
        Taller creado = service.crear(TallerApiMapper.toDomain(request));
        return ResponseEntity
                .created(URI.create("/api/v1/talleres/" + creado.getIdentificador()))
                .body(TallerApiMapper.toApi(creado));
    }

    @Operation(summary = "Actualizar taller",
            description = "Sustituye los seis campos del taller indicado conservando su ID.")
    @ApiResponse(responseCode = "200", description = "Taller actualizado")
    @ApiResponse(responseCode = "400", description = "ID o cuerpo inválidos", content = @Content)
    @ApiResponse(responseCode = "404", description = "El taller no existe", content = @Content)
    @PutMapping("/{id}")
    public ResponseEntity<TallerResponse> actualizar(
            @Parameter(description = "Identificador positivo del taller") @PathVariable("id") @Positive long id,
            @Valid @RequestBody TallerRequest request) {
        return service.actualizar(id, TallerApiMapper.toDomain(request))
                .map(taller -> ResponseEntity.ok(TallerApiMapper.toApi(taller)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar taller")
    @ApiResponse(responseCode = "204", description = "Taller eliminado")
    @ApiResponse(responseCode = "400", description = "ID inválido", content = @Content)
    @ApiResponse(responseCode = "404", description = "El taller no existe", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador positivo del taller") @PathVariable("id") @Positive long id) {
        return service.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Buscar talleres por nombre",
            description = "Talleres cuyo nombre contiene el texto literal (distingue mayúsculas y tildes), ordenados por ID.")
    @ApiResponse(responseCode = "200", description = "Talleres coincidentes o lista vacía")
    @ApiResponse(responseCode = "400", description = "Filtro ausente o inválido", content = @Content)
    @GetMapping("/busquedas/nombre")
    public List<TallerResponse> buscarPorNombre(
            @Parameter(description = "Fragmento del nombre, hasta 120 caracteres")
            @RequestParam("texto") @NotBlank @Size(max = 120) String texto) {
        return service.buscarPorNombre(texto).stream().map(TallerApiMapper::toApi).toList();
    }

    @Operation(summary = "Buscar talleres por categoría y duración máxima",
            description = "Talleres de la categoría exacta con duración menor o igual al máximo, ordenados por duración e ID.")
    @ApiResponse(responseCode = "200", description = "Talleres coincidentes o lista vacía")
    @ApiResponse(responseCode = "400", description = "Filtro ausente o inválido", content = @Content)
    @GetMapping("/busquedas/categoria-y-duracion")
    public List<TallerResponse> buscarPorCategoriaYDuracion(
            @Parameter(description = "Categoría exacta, hasta 60 caracteres")
            @RequestParam("categoria") @NotBlank @Size(max = 60) String categoria,
            @Parameter(description = "Duración máxima en minutos (1 a 600)")
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        return service.buscarPorCategoriaYDuracion(categoria, maxMinutos)
                .stream().map(TallerApiMapper::toApi).toList();
    }

    @Operation(summary = "Taller más barato para un grupo",
            description = "Entre los talleres que admiten al grupo y cuya duración no supera el máximo, "
                    + "devuelve el de menor precio; desempata por menor ID.")
    @ApiResponse(responseCode = "200", description = "Taller elegido")
    @ApiResponse(responseCode = "400", description = "Filtro ausente o inválido", content = @Content)
    @ApiResponse(responseCode = "404", description = "Ningún taller cumple los filtros", content = @Content)
    @GetMapping("/busquedas/mas-barato-para-grupo")
    public ResponseEntity<TallerResponse> buscarMasBaratoParaGrupo(
            @Parameter(description = "Tamaño del grupo (1 a 20)")
            @RequestParam("participantes") @Min(1) @Max(20) int participantes,
            @Parameter(description = "Duración máxima en minutos (1 a 600)")
            @RequestParam("maxMinutos") @Min(1) @Max(600) int maxMinutos) {
        return service.buscarMasBaratoParaGrupo(participantes, maxMinutos)
                .map(taller -> ResponseEntity.ok(TallerApiMapper.toApi(taller)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}