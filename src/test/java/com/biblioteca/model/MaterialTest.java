package com.biblioteca.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MaterialTest {

    private Libro libro() {
        return new Libro("Clean Code", "Robert C. Martin", "9780132350884", 2008, 464, 2);
    }

    private Revista revista() {
        return new Revista("Semana", "Publicaciones Semana", 2150, 2025, 1);
    }

    @Test
    @DisplayName("Polimorfismo: cada subtipo define sus días de préstamo y su multa")
    void cadaTipoDefineSusReglas() {
        List<Material> materiales = List.of(libro(), revista());

        assertThat(materiales).extracting(Material::getTipo).containsExactly("LIBRO", "REVISTA");
        assertThat(materiales).extracting(Material::getDiasMaximoPrestamo)
                .containsExactly(Libro.DIAS_PRESTAMO, Revista.DIAS_PRESTAMO);
        assertThat(materiales.get(0).calcularMulta(3)).isEqualByComparingTo("3000");
        assertThat(materiales.get(1).calcularMulta(3)).isEqualByComparingTo("1500");
    }

    @Test
    @DisplayName("Sin retraso o con devolución anticipada no hay multa")
    void sinRetrasoNoHayMulta() {
        assertThat(libro().calcularMulta(0)).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(libro().calcularMulta(-4)).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Sobrecarga: calcularMulta con fechas da el mismo resultado que con días")
    void sobrecargaConFechas() {
        LocalDate limite = LocalDate.of(2026, 3, 10);
        LocalDate devolucion = LocalDate.of(2026, 3, 15);

        assertThat(libro().calcularMulta(limite, devolucion)).isEqualByComparingTo(libro().calcularMulta(5));
    }

    @Test
    @DisplayName("Encapsulamiento: prestar y devolver mantienen los ejemplares en rango")
    void prestarYDevolver() {
        Libro libro = libro();

        libro.prestar();
        libro.prestar();

        assertThat(libro.estaDisponible()).isFalse();
        assertThat(libro.getEjemplaresPrestados()).isEqualTo(2);
        assertThatThrownBy(libro::prestar).isInstanceOf(IllegalStateException.class);

        libro.devolver();
        libro.devolver();

        assertThat(libro.getEjemplaresDisponibles()).isEqualTo(2);
        assertThatThrownBy(libro::devolver).isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Cambiar el total conserva los ejemplares prestados")
    void cambiarTotalConservaPrestados() {
        Libro libro = libro();
        libro.prestar();

        libro.cambiarEjemplaresTotales(5);

        assertThat(libro.getEjemplaresTotales()).isEqualTo(5);
        assertThat(libro.getEjemplaresDisponibles()).isEqualTo(4);
        assertThatThrownBy(() -> libro.cambiarEjemplaresTotales(0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("No se puede dejar el total por debajo de los prestados")
    void totalMenorQuePrestadosFalla() {
        Libro libro = libro();
        libro.prestar();
        libro.prestar();

        assertThatThrownBy(() -> libro.cambiarEjemplaresTotales(1)).isInstanceOf(IllegalStateException.class);
    }
}
