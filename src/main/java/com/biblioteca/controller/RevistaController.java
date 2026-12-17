package com.biblioteca.controller;

import com.biblioteca.dto.RevistaRequest;
import com.biblioteca.dto.RevistaResponse;
import com.biblioteca.service.RevistaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/revistas")
@Tag(name = "Revistas", description = "CRUD de revistas")
public class RevistaController {

    private final RevistaService revistaService;

    public RevistaController(RevistaService revistaService) {
        this.revistaService = revistaService;
    }

    @GetMapping
    @Operation(summary = "Listar revistas")
    public List<RevistaResponse> listar() {
        return revistaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar una revista por id")
    public RevistaResponse buscar(@PathVariable Long id) {
        return revistaService.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Registrar una revista")
    public ResponseEntity<RevistaResponse> crear(@Valid @RequestBody RevistaRequest request) {
        RevistaResponse creada = revistaService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una revista")
    public RevistaResponse actualizar(@PathVariable Long id, @Valid @RequestBody RevistaRequest request) {
        return revistaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una revista sin préstamos registrados")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        revistaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
