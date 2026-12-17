package com.biblioteca.dto;

/** Datos de un libro que devuelve la API. */
public record LibroResponse(
        Long id,
        String titulo,
        String autor,
        String isbn,
        Integer anioPublicacion,
        Integer numeroPaginas,
        Integer ejemplaresTotales,
        Integer ejemplaresDisponibles,
        int diasMaximoPrestamo
) {
}
