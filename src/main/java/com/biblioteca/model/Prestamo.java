package com.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Préstamo de un material a un socio.
 *
 * <p>La fecha límite y la multa dependen del tipo real del material (polimorfismo):
 * el préstamo no sabe si es un libro o una revista, solo le pregunta al material.
 */
@Entity
@Table(name = "prestamos")
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Relación muchos a uno: muchos préstamos pueden ser del mismo material. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    /** Relación muchos a uno: muchos préstamos pueden ser del mismo socio. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;

    @Column(name = "fecha_prestamo", nullable = false)
    private LocalDate fechaPrestamo;

    @Column(name = "fecha_limite", nullable = false)
    private LocalDate fechaLimite;

    @Column(name = "fecha_devolucion")
    private LocalDate fechaDevolucion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal multa = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoPrestamo estado = EstadoPrestamo.ACTIVO;

    protected Prestamo() {
    }

    /**
     * Crea el préstamo y descuenta un ejemplar del material.
     */
    public Prestamo(Material material, Socio socio, LocalDate fechaPrestamo) {
        material.prestar();
        this.material = material;
        this.socio = socio;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaLimite = fechaPrestamo.plusDays(material.getDiasMaximoPrestamo());
    }

    /**
     * Registra la devolución, calcula la multa y repone el ejemplar.
     *
     * @throws IllegalStateException si el préstamo ya fue devuelto
     */
    public void devolver(LocalDate fecha) {
        if (estaDevuelto()) {
            throw new IllegalStateException("El préstamo ya fue devuelto");
        }
        this.fechaDevolucion = fecha;
        this.multa = material.calcularMulta(fechaLimite, fecha);
        this.estado = EstadoPrestamo.DEVUELTO;
        material.devolver();
    }

    public boolean estaDevuelto() {
        return estado == EstadoPrestamo.DEVUELTO;
    }

    public Long getId() {
        return id;
    }

    public Material getMaterial() {
        return material;
    }

    public Socio getSocio() {
        return socio;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public BigDecimal getMulta() {
        return multa;
    }

    public EstadoPrestamo getEstado() {
        return estado;
    }
}
