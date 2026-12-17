package com.biblioteca.dto;

import com.biblioteca.validation.AnioNoFuturo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos de entrada para crear o actualizar una revista. */
public record RevistaRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 200, message = "El título admite máximo 200 caracteres")
        String titulo,

        @NotBlank(message = "La editorial es obligatoria")
        @Size(max = 120, message = "La editorial admite máximo 120 caracteres")
        String editorial,

        @NotNull(message = "El número de edición es obligatorio")
        @Min(value = 1, message = "El número de edición debe ser mayor que 0")
        Integer numeroEdicion,

        @NotNull(message = "El año de publicación es obligatorio")
        @Min(value = 1450, message = "El año de publicación no puede ser anterior a 1450")
        @AnioNoFuturo(message = "El año de publicación no puede ser posterior al año actual")
        Integer anioPublicacion,

        @NotNull(message = "Los ejemplares totales son obligatorios")
        @Min(value = 1, message = "Debe existir al menos 1 ejemplar")
        @Max(value = 1000, message = "No se admiten más de 1000 ejemplares")
        Integer ejemplaresTotales
) {
}
