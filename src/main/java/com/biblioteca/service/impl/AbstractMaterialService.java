package com.biblioteca.service.impl;

import com.biblioteca.exception.ReglaNegocioException;
import com.biblioteca.model.Material;
import com.biblioteca.repository.PrestamoRepository;

/**
 * Reglas comunes a todos los servicios de materiales (herencia en la capa de servicio).
 */
public abstract class AbstractMaterialService {

    private final PrestamoRepository prestamoRepository;

    protected AbstractMaterialService(PrestamoRepository prestamoRepository) {
        this.prestamoRepository = prestamoRepository;
    }

    /** No se puede dejar el inventario por debajo de los ejemplares que están prestados. */
    protected void validarNuevoTotal(Material material, int nuevoTotal) {
        if (nuevoTotal < material.getEjemplaresPrestados()) {
            throw new ReglaNegocioException("No se puede reducir el total a " + nuevoTotal + ": hay "
                    + material.getEjemplaresPrestados() + " ejemplares prestados");
        }
    }

    /** Un material con préstamos registrados conserva su historial y no se elimina. */
    protected void validarEliminacion(Material material) {
        if (prestamoRepository.existsByMaterialId(material.getId())) {
            throw new ReglaNegocioException("No se puede eliminar '" + material.getTitulo()
                    + "' porque tiene préstamos registrados");
        }
    }
}
