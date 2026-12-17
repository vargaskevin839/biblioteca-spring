package com.biblioteca.config;

import com.biblioteca.model.Libro;
import com.biblioteca.model.Revista;
import com.biblioteca.model.Socio;
import com.biblioteca.repository.LibroRepository;
import com.biblioteca.repository.RevistaRepository;
import com.biblioteca.repository.SocioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Carga datos de ejemplo al arrancar. Se desactiva con {@code biblioteca.datos-demo=false}.
 */
@Component
@ConditionalOnProperty(name = "biblioteca.datos-demo", havingValue = "true")
public class DatosIniciales implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DatosIniciales.class);

    private final LibroRepository libroRepository;
    private final RevistaRepository revistaRepository;
    private final SocioRepository socioRepository;

    public DatosIniciales(LibroRepository libroRepository, RevistaRepository revistaRepository,
                          SocioRepository socioRepository) {
        this.libroRepository = libroRepository;
        this.revistaRepository = revistaRepository;
        this.socioRepository = socioRepository;
    }

    @Override
    public void run(String... args) {
        if (libroRepository.count() > 0) {
            return;
        }
        libroRepository.saveAll(List.of(
                new Libro("Cien años de soledad", "Gabriel García Márquez", "9780307474728", 1967, 471, 3),
                new Libro("Clean Code", "Robert C. Martin", "9780132350884", 2008, 464, 2),
                new Libro("Effective Java", "Joshua Bloch", "9780134685991", 2018, 412, 1)));
        revistaRepository.saveAll(List.of(
                new Revista("National Geographic", "National Geographic Society", 245, 2024, 2),
                new Revista("Semana", "Publicaciones Semana", 2150, 2025, 1)));
        socioRepository.saveAll(List.of(
                new Socio("Ana Torres", "1012345678", "ana.torres@correo.com"),
                new Socio("Luis Gómez", "1098765432", "luis.gomez@correo.com")));
        LOG.info("Datos de ejemplo cargados: 3 libros, 2 revistas y 2 socios");
    }
}
