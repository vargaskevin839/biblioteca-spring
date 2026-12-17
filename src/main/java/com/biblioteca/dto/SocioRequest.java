package com.biblioteca.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para crear o actualizar un socio.
 *
 * @param activo opcional; si no se envía, al crear queda activo y al actualizar no cambia
 */
public record SocioRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
        String nombre,

        @NotBlank(message = "El documento es obligatorio")
        @Pattern(regexp = "^\\d{6,12}$", message = "El documento debe tener entre 6 y 12 dígitos")
        String documento,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 120, message = "El email admite máximo 120 caracteres")
        String email,

        Boolean activo
) {
}
