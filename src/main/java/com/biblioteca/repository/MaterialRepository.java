package com.biblioteca.repository;

import com.biblioteca.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Consultas polimórficas: devuelve libros y revistas juntos. */
public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findByEjemplaresDisponiblesGreaterThan(int cantidad);
}
