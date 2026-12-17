package com.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Libro: hereda de {@link Material} y define sus propias reglas de préstamo.
 */
@Entity
@Table(name = "libros")
@PrimaryKeyJoinColumn(name = "material_id")
public class Libro extends Material {

    /** Un libro se presta por dos semanas. */
    public static final int DIAS_PRESTAMO = 14;
    /** Multa diaria por retraso de un libro. */
    public static final BigDecimal MULTA_DIARIA = new BigDecimal("1000");

    @Column(nullable = false, unique = true, length = 13)
    private String isbn;

    @Column(nullable = false, length = 120)
    private String autor;

    @Column(name = "numero_paginas", nullable = false)
    private Integer numeroPaginas;

    protected Libro() {
    }

    public Libro(String titulo, String autor, String isbn, int anioPublicacion,
                 int numeroPaginas, int ejemplaresTotales) {
        super(titulo, anioPublicacion, ejemplaresTotales);
        this.autor = autor;
        this.isbn = isbn;
        this.numeroPaginas = numeroPaginas;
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
        return "LIBRO";
    }

    /** Actualiza todos los datos editables del libro. */
    public void actualizar(String nuevoTitulo, String nuevoAutor, String nuevoIsbn, int nuevoAnio,
                           int nuevasPaginas, int nuevoTotal) {
        actualizarDatosBase(nuevoTitulo, nuevoAnio, nuevoTotal);
        this.autor = nuevoAutor;
        this.isbn = nuevoIsbn;
        this.numeroPaginas = nuevasPaginas;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getAutor() {
        return autor;
    }

    public Integer getNumeroPaginas() {
        return numeroPaginas;
    }
}
