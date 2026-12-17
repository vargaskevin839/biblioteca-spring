package com.biblioteca;

import com.biblioteca.model.Libro;
import com.biblioteca.model.Prestamo;
import com.biblioteca.model.Revista;
import com.biblioteca.model.Socio;
import com.biblioteca.repository.MaterialRepository;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.repository.SocioRepository;
import com.biblioteca.service.PrestamoService;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * DEF-05: listar préstamos debe resolverse con una sola consulta SQL, sin importar cuántos haya.
 */
@SpringBootTest(properties = {"biblioteca.datos-demo=false", "spring.jpa.properties.hibernate.generate_statistics=true"})
class ConsultasPrestamoTest {

    @Autowired
    private PrestamoService prestamoService;
    @Autowired
    private PrestamoRepository prestamoRepository;
    @Autowired
    private MaterialRepository materialRepository;
    @Autowired
    private SocioRepository socioRepository;
    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void listarPrestamosUsaUnaSolaConsulta() {
        for (int i = 0; i < 3; i++) {
            Socio socio = socioRepository.save(new Socio("Socio " + i, "7000000" + i, "s" + i + "@correo.com"));
            Libro libro = materialRepository.save(new Libro("Libro " + i, "Autor", "978000000000" + i, 2000, 100, 1));
            Revista revista = materialRepository.save(new Revista("Revista " + i, "Editorial", i + 1, 2020, 1));
            prestamoRepository.save(new Prestamo(libro, socio, LocalDate.of(2026, 1, 1)));
            prestamoRepository.save(new Prestamo(revista, socio, LocalDate.of(2026, 1, 1)));
        }
        Statistics estadisticas = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        estadisticas.clear();

        assertThat(prestamoService.listar(null)).hasSize(6);

        assertThat(estadisticas.getPrepareStatementCount()).isEqualTo(1);
    }
}
