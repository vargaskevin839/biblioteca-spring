package com.biblioteca.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción base del dominio. Cada subclase decide su código HTTP (polimorfismo),
 * así el manejador global no necesita un método por cada excepción.
 */
public abstract class BibliotecaException extends RuntimeException {

    protected BibliotecaException(String mensaje) {
        super(mensaje);
    }

    public abstract HttpStatus getStatus();
}
