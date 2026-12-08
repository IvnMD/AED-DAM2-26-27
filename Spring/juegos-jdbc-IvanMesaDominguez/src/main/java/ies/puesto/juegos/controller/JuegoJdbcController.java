package ies.puesto.juegos.controller;

import ies.puesto.juegos.controller.api.JuegoRequest;
import ies.puesto.juegos.controller.api.JuegoResponse;
import ies.puesto.juegos.controller.api.ResumenCategoriaResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/juegos")
@Tag(name = "Juegos", description = "Catálogo de juegos de mesa")
public class JuegoJdbcController {

    private final IJuegoService service;

    public JuegoJdbcController(IJuegoService service) {
        this.service = service;
    }


    @GetMapping
    @Operation(summary = "Lista todos los juegos ordenados por ID")
    @ApiResponse(responseCode = "200", description = "Lista de juegos")
    public List<JuegoResponse> listar() {
        return service.listar().stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta un juego por ID")
    @ApiResponse(responseCode = "200", description = "Juego encontrado")
    @ApiResponse(responseCode = "400", description = "ID no positivo")
    @ApiResponse(responseCode = "404", description = "Juego inexistente")
    public ResponseEntity<?> buscarPorId(@PathVariable @Positive long id) {
        return service.buscarPorId(id)
                .<ResponseEntity<?>>map(j -> ResponseEntity.ok(JuegoApiMapper.toApi(j)))
                .orElseGet(() -> noEncontrado("No existe el juego con id " + id));
    }

    @PostMapping
    @Operation(summary = "Crea un juego")
    @ApiResponse(responseCode = "201", description = "Creado; la cabecera Location apunta al recurso")
    @ApiResponse(responseCode = "400", description = "Cuerpo inválido")
    public ResponseEntity<JuegoResponse> crear(@Valid @RequestBody JuegoRequest request) {
        Juego creado = service.crear(JuegoApiMapper.toDomain(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.getIdentificador()).toUri();
        return ResponseEntity.created(location).body(JuegoApiMapper.toApi(creado));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un juego existente")
    @ApiResponse(responseCode = "200", description = "Juego actualizado")
    @ApiResponse(responseCode = "400", description = "ID o cuerpo inválido")
    @ApiResponse(responseCode = "404", description = "Juego inexistente")
    public ResponseEntity<?> actualizar(@PathVariable @Positive long id,
                                        @Valid @RequestBody JuegoRequest request) {
        return service.actualizar(id, JuegoApiMapper.toDomain(request))
                .<ResponseEntity<?>>map(j -> ResponseEntity.ok(JuegoApiMapper.toApi(j)))
                .orElseGet(() -> noEncontrado("No existe el juego con id " + id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un juego")
    @ApiResponse(responseCode = "204", description = "Eliminado")
    @ApiResponse(responseCode = "400", description = "ID no positivo")
    @ApiResponse(responseCode = "404", description = "Juego inexistente")
    public ResponseEntity<?> eliminar(@PathVariable @Positive long id) {
        if (service.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return noEncontrado("No existe el juego con id " + id);
    }


    @GetMapping("/busquedas/por-nombre")
    @Operation(summary = "Busca juegos cuyo nombre contenga el texto")
    @ApiResponse(responseCode = "200", description = "Lista (puede ser vacía)")
    @ApiResponse(responseCode = "400", description = "Parámetro ausente o inválido")
    public List<JuegoResponse> buscarPorNombre(
            @Parameter(description = "Texto a buscar (sin % ni _)", example = "Bruma")
            @RequestParam @NotBlank @Size(max = 120) @Pattern(regexp = "[^%_]*") String texto) {
        return service.buscarPorNombre(texto).stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/por-precio-y-duracion")
    @Operation(summary = "Busca por intervalo de precio y duración máxima")
    @ApiResponse(responseCode = "200", description = "Lista (puede ser vacía)")
    @ApiResponse(responseCode = "400", description = "Parámetros ausentes, fuera de rango o desde > hasta")
    public List<JuegoResponse> buscarPorPrecioYDuracion(
            @Parameter(description = "Precio mínimo en céntimos", example = "1500")
            @RequestParam @Min(0) @Max(1_000_000) int desde,
            @Parameter(description = "Precio máximo en céntimos", example = "2900")
            @RequestParam @Min(0) @Max(1_000_000) int hasta,
            @Parameter(description = "Duración máxima en minutos", example = "45")
            @RequestParam @Min(1) @Max(600) int maxMinutos) {
        if (desde > hasta) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'desde' debe ser menor o igual que 'hasta'");
        }
        return service.buscarPorPrecioYDuracion(desde, hasta, maxMinutos).stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/para-grupo")
    @Operation(summary = "Juegos aptos para un tamaño de grupo")
    @ApiResponse(responseCode = "200", description = "Lista (puede ser vacía)")
    @ApiResponse(responseCode = "400", description = "Parámetro ausente o fuera de rango")
    public List<JuegoResponse> buscarParaGrupo(
            @Parameter(description = "Número de jugadores", example = "5")
            @RequestParam @Min(1) @Max(20) int jugadores) {
        return service.buscarParaGrupo(jugadores).stream().map(JuegoApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/mas-corto")
    @Operation(summary = "Juego más corto de una categoría")
    @ApiResponse(responseCode = "200", description = "Juego encontrado")
    @ApiResponse(responseCode = "400", description = "Parámetro ausente o inválido")
    @ApiResponse(responseCode = "404", description = "Categoría sin juegos")
    public ResponseEntity<?> buscarMasCortoDeCategoria(
            @Parameter(description = "Categoría exacta", example = "Estrategia")
            @RequestParam @NotBlank @Size(max = 60) String categoria) {
        return service.buscarMasCortoDeCategoria(categoria)
                .<ResponseEntity<?>>map(j -> ResponseEntity.ok(JuegoApiMapper.toApi(j)))
                .orElseGet(() -> noEncontrado("No hay juegos en la categoría " + categoria));
    }

    @GetMapping("/busquedas/resumen-categorias")
    @Operation(summary = "Categorías con al menos N juegos")
    @ApiResponse(responseCode = "200", description = "Lista (puede ser vacía)")
    @ApiResponse(responseCode = "400", description = "Parámetro ausente o menor que 1")
    public List<ResumenCategoriaResponse> buscarCategoriasConMinimoDeJuegos(
            @Parameter(description = "Mínimo de juegos por categoría", example = "2")
            @RequestParam @Min(1) int minimo) {
        return service.buscarCategoriasConMinimoDeJuegos(minimo).stream().map(JuegoApiMapper::toApi).toList();
    }

    private static ResponseEntity<ProblemDetail> noEncontrado(String detalle) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detalle));
    }
}