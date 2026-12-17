package com.biblioteca.dto;

/** Datos de una revista que devuelve la API. */
public record RevistaResponse(
        Long id,
        String titulo,
        String editorial,
        Integer numeroEdicion,
        Integer anioPublicacion,
        Integer ejemplaresTotales,
        Integer ejemplaresDisponibles,
        int diasMaximoPrestamo
) {
}
