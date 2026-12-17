package com.biblioteca.service;

import com.biblioteca.dto.MaterialResponse;

import java.util.List;

/** Consulta conjunta de todo el catálogo (libros y revistas). */
public interface MaterialService {

    List<MaterialResponse> listar(boolean soloDisponibles);
}
