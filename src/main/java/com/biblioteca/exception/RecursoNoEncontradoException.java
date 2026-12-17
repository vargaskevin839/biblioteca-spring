package com.biblioteca.exception;

import org.springframework.http.HttpStatus;

/** El recurso pedido no existe: HTTP 404. */
public class RecursoNoEncontradoException extends BibliotecaException {

    public RecursoNoEncontradoException(String recurso, Long id) {
        super(recurso + " con id " + id + " no existe");
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
