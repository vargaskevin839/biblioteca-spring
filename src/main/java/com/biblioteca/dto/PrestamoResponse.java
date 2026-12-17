package com.biblioteca.dto;

import com.biblioteca.model.EstadoPrestamo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos de un préstamo que devuelve la API. */
public record PrestamoResponse(
        Long id,
        Long socioId,
        String socioNombre,
        Long materialId,
        String materialTitulo,
        String tipoMaterial,
        LocalDate fechaPrestamo,
        LocalDate fechaLimite,
        LocalDate fechaDevolucion,
        BigDecimal multa,
        EstadoPrestamo estado
) {
}
