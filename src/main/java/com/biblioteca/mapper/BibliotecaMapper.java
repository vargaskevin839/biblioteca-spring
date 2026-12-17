package com.biblioteca.mapper;

import com.biblioteca.dto.LibroResponse;
import com.biblioteca.dto.MaterialResponse;
import com.biblioteca.dto.PrestamoResponse;
import com.biblioteca.dto.RevistaResponse;
import com.biblioteca.dto.SocioResponse;
import com.biblioteca.model.Libro;
import com.biblioteca.model.Material;
import com.biblioteca.model.Prestamo;
import com.biblioteca.model.Revista;
import com.biblioteca.model.Socio;

/**
 * Convierte entidades en DTOs de respuesta. Así la API nunca expone las entidades JPA.
 */
public final class BibliotecaMapper {

    private BibliotecaMapper() {
    }

    public static LibroResponse aLibroResponse(Libro libro) {
        return new LibroResponse(libro.getId(), libro.getTitulo(), libro.getAutor(), libro.getIsbn(),
                libro.getAnioPublicacion(), libro.getNumeroPaginas(), libro.getEjemplaresTotales(),
                libro.getEjemplaresDisponibles(), libro.getDiasMaximoPrestamo());
    }

    public static RevistaResponse aRevistaResponse(Revista revista) {
        return new RevistaResponse(revista.getId(), revista.getTitulo(), revista.getEditorial(),
                revista.getNumeroEdicion(), revista.getAnioPublicacion(), revista.getEjemplaresTotales(),
                revista.getEjemplaresDisponibles(), revista.getDiasMaximoPrestamo());
    }

    /** Funciona igual para cualquier subtipo: los métodos llamados son polimórficos. */
    public static MaterialResponse aMaterialResponse(Material material) {
        return new MaterialResponse(material.getId(), material.getTipo(), material.getTitulo(),
                material.getAnioPublicacion(), material.getEjemplaresDisponibles(),
                material.getDiasMaximoPrestamo(), material.getMultaPorDia());
    }

    public static SocioResponse aSocioResponse(Socio socio) {
        return new SocioResponse(socio.getId(), socio.getNombre(), socio.getDocumento(), socio.getEmail(),
                socio.isActivo());
    }

    public static PrestamoResponse aPrestamoResponse(Prestamo prestamo) {
        Material material = prestamo.getMaterial();
        Socio socio = prestamo.getSocio();
        return new PrestamoResponse(prestamo.getId(), socio.getId(), socio.getNombre(), material.getId(),
                material.getTitulo(), material.getTipo(), prestamo.getFechaPrestamo(), prestamo.getFechaLimite(),
                prestamo.getFechaDevolucion(), prestamo.getMulta(), prestamo.getEstado());
    }
}
