package com.biblioteca.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Datos de entrada para registrar un préstamo. */
public record PrestamoRequest(
        @NotNull(message = "El id del socio es obligatorio")
        @Positive(message = "El id del socio debe ser positivo")
        Long socioId,

        @NotNull(message = "El id del material es obligatorio")
        @Positive(message = "El id del material debe ser positivo")
        Long materialId
) {
}
