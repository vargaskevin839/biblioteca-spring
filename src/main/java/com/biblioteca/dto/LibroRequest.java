package com.biblioteca.dto;

import com.biblioteca.validation.AnioNoFuturo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos de entrada para crear o actualizar un libro. */
public record LibroRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 200, message = "El título admite máximo 200 caracteres")
        String titulo,

        @NotBlank(message = "El autor es obligatorio")
        @Size(max = 120, message = "El autor admite máximo 120 caracteres")
        String autor,

        @NotBlank(message = "El ISBN es obligatorio")
        @Pattern(regexp = "^(\\d{9}[\\dX]|97[89]\\d{10})$",
                message = "El ISBN debe tener 10 caracteres (ISBN-10) o 13 dígitos que empiecen por 978/979")
        String isbn,

        @NotNull(message = "El año de publicación es obligatorio")
        @Min(value = 1450, message = "El año de publicación no puede ser anterior a 1450")
        @AnioNoFuturo(message = "El año de publicación no puede ser posterior al año actual")
        Integer anioPublicacion,

        @NotNull(message = "El número de páginas es obligatorio")
        @Min(value = 1, message = "El libro debe tener al menos 1 página")
        @Max(value = 10000, message = "El número de páginas no puede superar 10000")
        Integer numeroPaginas,

        @NotNull(message = "Los ejemplares totales son obligatorios")
        @Min(value = 1, message = "Debe existir al menos 1 ejemplar")
        @Max(value = 1000, message = "No se admiten más de 1000 ejemplares")
        Integer ejemplaresTotales
) {
}
