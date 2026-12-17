package com.biblioteca.controller;

import com.biblioteca.dto.MaterialResponse;
import com.biblioteca.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/materiales")
@Tag(name = "Catálogo", description = "Consulta conjunta de libros y revistas (polimorfismo)")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    @Operation(summary = "Listar todo el catálogo, opcionalmente solo lo disponible")
    public List<MaterialResponse> listar(@RequestParam(defaultValue = "false") boolean disponibles) {
        return materialService.listar(disponibles);
    }
}
