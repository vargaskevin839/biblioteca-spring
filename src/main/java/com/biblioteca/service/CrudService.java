package com.biblioteca.service;

import java.util.List;

/**
 * Contrato genérico de operaciones CRUD.
 *
 * <p>Abstracción + polimorfismo: los servicios de libros, revistas y socios comparten
 * la misma interfaz, cada uno con su propia implementación.
 *
 * @param <Q> DTO de entrada (request)
 * @param <R> DTO de salida (response)
 * @param <I> tipo del identificador
 */
public interface CrudService<Q, R, I> {

    List<R> listar();

    R buscarPorId(I id);

    R crear(Q request);

    R actualizar(I id, Q request);

    void eliminar(I id);
}
