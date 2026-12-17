package com.biblioteca.model;

import java.math.BigDecimal;

/**
 * Contrato de todo lo que la biblioteca puede prestar.
 *
 * <p>Abstracción: define QUÉ se puede hacer con un elemento prestable sin decir CÓMO.
 * Cada tipo de material decide sus días de préstamo y su multa (polimorfismo).
 */
public interface Prestable {

    /** Días que el material puede estar prestado antes de generar multa. */
    int getDiasMaximoPrestamo();

    /** Valor de la multa por cada día de retraso. */
    BigDecimal getMultaPorDia();

    /** Indica si queda al menos un ejemplar para prestar. */
    boolean estaDisponible();

    /** Descuenta un ejemplar disponible. */
    void prestar();

    /** Repone un ejemplar disponible. */
    void devolver();
}
