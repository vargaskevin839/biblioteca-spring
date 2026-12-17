package com.biblioteca.service;

import com.biblioteca.dto.PrestamoRequest;
import com.biblioteca.dto.PrestamoResponse;
import com.biblioteca.model.EstadoPrestamo;

import java.util.List;

public interface PrestamoService {

    /** Lista todos los préstamos o solo los de un estado si se indica. */
    List<PrestamoResponse> listar(EstadoPrestamo estado);

    PrestamoResponse buscarPorId(Long id);

    PrestamoResponse prestar(PrestamoRequest request);

    PrestamoResponse devolver(Long id);

    void eliminar(Long id);
}
