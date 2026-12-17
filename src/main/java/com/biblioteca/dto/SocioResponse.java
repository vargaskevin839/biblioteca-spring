package com.biblioteca.dto;

/** Datos de un socio que devuelve la API. */
public record SocioResponse(
        Long id,
        String nombre,
        String documento,
        String email,
        boolean activo
) {
}
