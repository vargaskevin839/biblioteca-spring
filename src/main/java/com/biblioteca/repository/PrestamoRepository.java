package com.biblioteca.repository;

import com.biblioteca.model.EstadoPrestamo;
import com.biblioteca.model.Prestamo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Las consultas de listado cargan material y socio en la misma consulta ({@code @EntityGraph})
 * para evitar el problema N+1: una consulta extra por cada préstamo al armar la respuesta.
 */
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    long countBySocioIdAndEstado(Long socioId, EstadoPrestamo estado);

    boolean existsByMaterialId(Long materialId);

    boolean existsBySocioId(Long socioId);

    @Override
    @EntityGraph(attributePaths = {"material", "socio"})
    List<Prestamo> findAll();

    @EntityGraph(attributePaths = {"material", "socio"})
    List<Prestamo> findBySocioId(Long socioId);

    @EntityGraph(attributePaths = {"material", "socio"})
    List<Prestamo> findByEstado(EstadoPrestamo estado);
}
