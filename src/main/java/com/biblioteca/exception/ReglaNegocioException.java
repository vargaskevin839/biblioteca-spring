package com.biblioteca.exception;

import org.springframework.http.HttpStatus;

/** La operación viola una regla de negocio de la biblioteca: HTTP 409. */
public class ReglaNegocioException extends BibliotecaException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
