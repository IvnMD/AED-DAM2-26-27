package ies.puesto.talleres.controller;

import ies.puesto.talleres.api.TallerRequest;
import ies.puesto.talleres.api.TallerResponse;
import ies.puesto.talleres.mapper.TallerApiMapper;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;
import ies.puesto.talleres.service.ITallerService;
import jakarta.validation.Valid;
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

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/talleres")
public class TallerJpaController {

    private final ITallerService service;

    public TallerJpaController(ITallerService service) {
        this.service = service;
    }

    @GetMapping
    public List<TallerResponse> listar() {
        return service.listar()
                .stream()
                .map(TallerApiMapper::toApi)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TallerResponse> buscarPorId(@Valid @PathVariable("id") long id) {
        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }
        return service.buscarPorId(id)
                .map(taller -> ResponseEntity.ok(TallerApiMapper.toApi(taller)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TallerResponse> crear(@Valid @RequestBody(required = false) TallerRequest request) {
        if (request == null) {
            return ResponseEntity.badRequest().build();
        }
        final DatosTaller datos;
        try {
            datos = TallerApiMapper.toDomain(request);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        Taller creado = service.crear(datos);
        return ResponseEntity
                .created(URI.create("/api/v1/talleres/" + creado.getIdentificador()))
                .body(TallerApiMapper.toApi(creado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TallerResponse> actualizar(
            @PathVariable("id") long id,@Valid
            @RequestBody(required = false) TallerRequest request) {
        if (id <= 0 || request == null) {
            return ResponseEntity.badRequest().build();
        }
        final DatosTaller datos;
        try {
            datos = TallerApiMapper.toDomain(request);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        return service.actualizar(id, datos)
                .map(taller -> ResponseEntity.ok(TallerApiMapper.toApi(taller)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<TallerResponse> eliminar(@Valid @PathVariable("id") long id) {
        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }
        return service.eliminar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/busquedas/nombre")
    public ResponseEntity<List<TallerResponse>> buscarPorNombre(@Valid @RequestParam("texto") String texto) {
        if (texto == null || texto.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        List<TallerResponse> resultados = service.buscarPorNombre(texto)
                .stream()
                .map(TallerApiMapper::toApi)
                .toList();
        return ResponseEntity.ok(resultados);
    }

    @GetMapping("/busquedas/categoria-y-duracion")
    public ResponseEntity<List<TallerResponse>> buscarPorCategoriaYDuracion(
            @Valid
            @RequestParam("categoria") String categoria,
            @RequestParam("maxMinutos") int maxMinutos) {
        if (categoria == null || categoria.isBlank() || maxMinutos <= 0) {
            return ResponseEntity.badRequest().build();
        }
        List<TallerResponse> resultados = service.buscarPorCategoriaYDuracion(categoria, maxMinutos)
                .stream()
                .map(TallerApiMapper::toApi)
                .toList();
        return ResponseEntity.ok(resultados);
    }

    @GetMapping("/busquedas/mas-barato-para-grupo")
    public ResponseEntity<TallerResponse> buscarMasBaratoParaGrupo(
            @Valid
            @RequestParam("participantes") int participantes,
            @RequestParam("maxMinutos") int maxMinutos) {
        if (participantes <= 0 || maxMinutos <= 0) {
            return ResponseEntity.badRequest().build();
        }
        return service.buscarMasBaratoParaGrupo(participantes, maxMinutos)
                .map(taller -> ResponseEntity.ok(TallerApiMapper.toApi(taller)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
