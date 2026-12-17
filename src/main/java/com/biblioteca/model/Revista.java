package com.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Revista: hereda de {@link Material}; se presta por menos tiempo y con multa menor que un libro.
 */
@Entity
@Table(name = "revistas")
@PrimaryKeyJoinColumn(name = "material_id")
public class Revista extends Material {

    /** Una revista se presta por cinco días. */
    public static final int DIAS_PRESTAMO = 5;
    /** Multa diaria por retraso de una revista. */
    public static final BigDecimal MULTA_DIARIA = new BigDecimal("500");

    @Column(nullable = false, length = 120)
    private String editorial;

    @Column(name = "numero_edicion", nullable = false)
    private Integer numeroEdicion;

    protected Revista() {
    }

    public Revista(String titulo, String editorial, int numeroEdicion, int anioPublicacion, int ejemplaresTotales) {
        super(titulo, anioPublicacion, ejemplaresTotales);
        this.editorial = editorial;
        this.numeroEdicion = numeroEdicion;
    }

    @Override
    public int getDiasMaximoPrestamo() {
        return DIAS_PRESTAMO;
    }

    @Override
    public BigDecimal getMultaPorDia() {
        return MULTA_DIARIA;
    }

    @Override
    public String getTipo() {
        return "REVISTA";
    }

    /** Actualiza todos los datos editables de la revista. */
    public void actualizar(String nuevoTitulo, String nuevaEditorial, int nuevaEdicion, int nuevoAnio,
                           int nuevoTotal) {
        actualizarDatosBase(nuevoTitulo, nuevoAnio, nuevoTotal);
        this.editorial = nuevaEditorial;
        this.numeroEdicion = nuevaEdicion;
    }

    public String getEditorial() {
        return editorial;
    }

    public Integer getNumeroEdicion() {
        return numeroEdicion;
    }
}
