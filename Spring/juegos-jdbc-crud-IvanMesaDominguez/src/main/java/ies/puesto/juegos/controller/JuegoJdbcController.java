package ies.puesto.juegos.controller;

import ies.puesto.juegos.api.JuegoRequest;
import ies.puesto.juegos.api.JuegoResponse;

import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/juegos")
public class JuegoJdbcController {

    private final IJuegoService juegoService;

    public JuegoJdbcController(@Qualifier("juegoService") IJuegoService juegoService) {
        this.juegoService = juegoService;
    }


    @GetMapping
    @Operation(summary = "Lista los juegos ordenados por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de juegos, puede estar vacía")
    })
    public List<JuegoResponse> listar() {
        List<Juego> juegoList = juegoService.listar();
        List<JuegoResponse> juegoResponseList = new ArrayList<>();
        for (Juego juego:juegoList) {
            juegoResponseList.add(JuegoApiMapper.toApi(juego));
        }
        return juegoResponseList;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca un juego por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego encontrado"),
            @ApiResponse(responseCode = "400", description = "ID inválido"),
            @ApiResponse(responseCode = "404", description = "El juego no existe")
    })
    public ResponseEntity<?> buscarPorId(@PathVariable("id") long id) {
        Optional<Juego> juegoOptional = juegoService.buscarPorId(id);
        if (juegoOptional.isEmpty()) {
            return ResponseEntity.of(Optional.empty());
        }
        JuegoResponse juegoResponse = JuegoApiMapper.toApi(juegoOptional.get());
        return  ResponseEntity.of(Optional.of((juegoResponse)));
    }

    @PostMapping
    @Operation(summary = "Crea un juego a partir de sus seis campos")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Juego creado"),
            @ApiResponse(responseCode = "400", description = "Cuerpo inválido")
    })
    public ResponseEntity<JuegoResponse> crear(@RequestBody JuegoRequest request) {
        if(request.categoria().isBlank()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        DatosJuego juegoDatos = JuegoApiMapper.toDomain(request);
        Juego juego = juegoService.crear(juegoDatos);
        JuegoResponse juegoResponse = JuegoApiMapper.toApi(juego);
        return   ResponseEntity.status(HttpStatus.CREATED).body(juegoResponse);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza todos los campos de un juego")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego actualizado"),
            @ApiResponse(responseCode = "400", description = "ID o cuerpo inválido"),
            @ApiResponse(responseCode = "404", description = "El juego no existe")
    })
    public ResponseEntity<?> actualizar(
            @PathVariable("id") long id,
            @RequestBody JuegoRequest request) {
        if (id <= 0 || request.minJugadores() > request.maxJugadores()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.of(juegoService.actualizar(id, JuegoApiMapper.toDomain(request))
                .map(JuegoApiMapper::toApi));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un juego")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Juego eliminado"),
            @ApiResponse(responseCode = "400", description = "ID inválido"),
            @ApiResponse(responseCode = "404", description = "El juego no existe")
    })
    public ResponseEntity<?> eliminar(@PathVariable("id") long id) {
        boolean respuesta = juegoService.eliminar(id);
        if (!respuesta) {
            return ResponseEntity.notFound().build(); //Esto devuelve un 404
        }
        return ResponseEntity.noContent().build();


    }

    @GetMapping("/busquedas/nombre")
    @Operation(summary = "Busca juegos cuyo nombre contiene un texto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coincidencias o lista vacía"),
            @ApiResponse(responseCode = "400", description = "Texto ausente o inválido")
    })
    public List<JuegoResponse> buscarPorNombre(@RequestParam("texto") String texto) {
        List<Juego> juegoList = juegoService.buscarPorNombre(texto);
        List<JuegoResponse> juegoResponseList = new ArrayList<>();
        for (Juego juego:juegoList) {
            juegoResponseList.add(JuegoApiMapper.toApi(juego));
        }
        return juegoResponseList;
    }

    @GetMapping("/busquedas/categoria-y-duracion")
    @Operation(summary = "Busca juegos por categoría y duración máxima")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coincidencias o lista vacía"),
            @ApiResponse(responseCode = "400", description = "Filtro ausente o inválido")
    })
    public List<JuegoResponse> buscarPorCategoriaYDuracion(
            @RequestParam("categoria") String categoria,
            @RequestParam("maxMinutos") int maxMinutos) {
        List<Juego> juegoList = juegoService.buscarPorCategoriaYDuracion(categoria, maxMinutos);
        List<JuegoResponse> juegoResponseList = new ArrayList<>();
        for (Juego juego:juegoList) {
            juegoResponseList.add(JuegoApiMapper.toApi(juego));
        }
        return juegoResponseList;
    }

    @GetMapping("/busquedas/mas-barato-para-grupo")
    @Operation(summary = "Devuelve el juego más barato para un grupo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego elegido"),
            @ApiResponse(responseCode = "400", description = "Filtro ausente o inválido"),
            @ApiResponse(responseCode = "404", description = "Ningún juego cumple los filtros")
    })
    public ResponseEntity<?> buscarMasBaratoParaGrupo(
            @RequestParam("jugadores") int jugadores,
            @RequestParam("maxMinutos") int maxMinutos) {
        return ResponseEntity.of(juegoService.buscarMasBaratoParaGrupo(jugadores, maxMinutos)
                .map(JuegoApiMapper::toApi));
    }
}