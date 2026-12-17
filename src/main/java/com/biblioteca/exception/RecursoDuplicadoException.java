package com.biblioteca.exception;

import org.springframework.http.HttpStatus;

/** Ya existe un recurso con un dato que debe ser único: HTTP 409. */
public class RecursoDuplicadoException extends BibliotecaException {

    public RecursoDuplicadoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
