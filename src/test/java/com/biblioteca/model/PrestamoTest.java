package com.biblioteca.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PrestamoTest {

    private static final LocalDate HOY = LocalDate.of(2026, 3, 1);

    private final Socio socio = new Socio("Ana Torres", "1012345678", "ana@correo.com");

    @Test
    void laFechaLimiteDependeDelTipoDeMaterial() {
        Prestamo deLibro = new Prestamo(new Libro("L", "A", "9780132350884", 2008, 100, 1), socio, HOY);
        Prestamo deRevista = new Prestamo(new Revista("R", "E", 1, 2025, 1), socio, HOY);

        assertThat(deLibro.getFechaLimite()).isEqualTo(HOY.plusDays(Libro.DIAS_PRESTAMO));
        assertThat(deRevista.getFechaLimite()).isEqualTo(HOY.plusDays(Revista.DIAS_PRESTAMO));
    }

    @Test
    void crearPrestamoDescuentaUnEjemplar() {
        Libro libro = new Libro("L", "A", "9780132350884", 2008, 100, 2);

        Prestamo prestamo = new Prestamo(libro, socio, HOY);

        assertThat(libro.getEjemplaresDisponibles()).isEqualTo(1);
        assertThat(prestamo.getEstado()).isEqualTo(EstadoPrestamo.ACTIVO);
    }

    @Test
    void devolverConRetrasoGeneraMultaYReponeEjemplar() {
        Revista revista = new Revista("R", "E", 1, 2025, 1);
        Prestamo prestamo = new Prestamo(revista, socio, HOY);

        prestamo.devolver(prestamo.getFechaLimite().plusDays(2));

        assertThat(prestamo.getMulta()).isEqualByComparingTo("1000");
        assertThat(prestamo.estaDevuelto()).isTrue();
        assertThat(revista.getEjemplaresDisponibles()).isEqualTo(1);
    }

    @Test
    void noSePuedeDevolverDosVeces() {
        Prestamo prestamo = new Prestamo(new Revista("R", "E", 1, 2025, 1), socio, HOY);
        prestamo.devolver(HOY);

        assertThatThrownBy(() -> prestamo.devolver(HOY)).isInstanceOf(IllegalStateException.class);
    }
}
