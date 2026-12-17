package com.biblioteca.dto;

import java.math.BigDecimal;

/** Vista resumida y común de cualquier material (libro o revista). */
public record MaterialResponse(
        Long id,
        String tipo,
        String titulo,
        Integer anioPublicacion,
        Integer ejemplaresDisponibles,
        int diasMaximoPrestamo,
        BigDecimal multaPorDia
) {
}
