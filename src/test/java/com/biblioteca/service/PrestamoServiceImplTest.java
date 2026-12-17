package com.biblioteca.service;

import com.biblioteca.dto.PrestamoRequest;
import com.biblioteca.dto.PrestamoResponse;
import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.exception.ReglaNegocioException;
import com.biblioteca.model.EstadoPrestamo;
import com.biblioteca.model.Libro;
import com.biblioteca.model.Prestamo;
import com.biblioteca.model.Revista;
import com.biblioteca.model.Socio;
import com.biblioteca.repository.MaterialRepository;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.repository.SocioRepository;
import com.biblioteca.service.impl.PrestamoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrestamoServiceImplTest {

    private static final ZoneId ZONA = ZoneId.of("America/Bogota");
    private static final LocalDate HOY = LocalDate.of(2026, 3, 1);

    @Mock
    private PrestamoRepository prestamoRepository;
    @Mock
    private SocioRepository socioRepository;
    @Mock
    private MaterialRepository materialRepository;

    private Socio socio;
    private Libro libro;
    private PrestamoRequest request;

    @BeforeEach
    void preparar() {
        socio = new Socio("Ana Torres", "1012345678", "ana@correo.com");
        ReflectionTestUtils.setField(socio, "id", 1L);
        libro = new Libro("Clean Code", "Robert C. Martin", "9780132350884", 2008, 464, 1);
        ReflectionTestUtils.setField(libro, "id", 10L);
        request = new PrestamoRequest(1L, 10L);
    }

    /** Crea el servicio con un reloj fijo en la fecha indicada. */
    private PrestamoServiceImpl servicioEn(LocalDate fecha) {
        Clock reloj = Clock.fixed(fecha.atStartOfDay(ZONA).toInstant(), ZONA);
        return new PrestamoServiceImpl(prestamoRepository, socioRepository, materialRepository, reloj);
    }

    private void socioYMaterialExisten() {
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(materialRepository.findById(10L)).thenReturn(Optional.of(libro));
    }

    @Test
    void prestarRegistraElPrestamoConFechaLimiteDelLibro() {
        socioYMaterialExisten();
        when(prestamoRepository.countBySocioIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(0L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        PrestamoResponse respuesta = servicioEn(HOY).prestar(request);

        assertThat(respuesta.fechaPrestamo()).isEqualTo(HOY);
        assertThat(respuesta.fechaLimite()).isEqualTo(HOY.plusDays(Libro.DIAS_PRESTAMO));
        assertThat(respuesta.tipoMaterial()).isEqualTo("LIBRO");
        assertThat(libro.getEjemplaresDisponibles()).isZero();
    }

    @Test
    void prestarASocioInexistenteLanza404() {
        when(socioRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicioEn(HOY).prestar(request)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void prestarMaterialInexistenteLanza404() {
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(materialRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicioEn(HOY).prestar(request))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Material");
    }

    @Test
    void prestarASocioInactivoLanza409() {
        socio.desactivar();
        socioYMaterialExisten();

        assertThatThrownBy(() -> servicioEn(HOY).prestar(request))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("inactivo");
    }

    @Test
    void prestarSuperandoElLimiteLanza409() {
        socioYMaterialExisten();
        when(prestamoRepository.countBySocioIdAndEstado(1L, EstadoPrestamo.ACTIVO))
                .thenReturn((long) PrestamoServiceImpl.MAX_PRESTAMOS_ACTIVOS);

        assertThatThrownBy(() -> servicioEn(HOY).prestar(request))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("máximo");
    }

    @Test
    void prestarSinEjemplaresLanza409() {
        libro.prestar();
        socioYMaterialExisten();
        when(prestamoRepository.countBySocioIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(0L);

        assertThatThrownBy(() -> servicioEn(HOY).prestar(request))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ejemplares");
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    void devolverATiempoNoGeneraMulta() {
        Prestamo prestamo = new Prestamo(libro, socio, HOY);
        when(prestamoRepository.findById(3L)).thenReturn(Optional.of(prestamo));

        PrestamoResponse respuesta = servicioEn(HOY.plusDays(Libro.DIAS_PRESTAMO)).devolver(3L);

        assertThat(respuesta.estado()).isEqualTo(EstadoPrestamo.DEVUELTO);
        assertThat(respuesta.multa()).isEqualByComparingTo("0");
    }

    @Test
    void devolverRevistaConRetrasoCalculaMulta() {
        Revista revista = new Revista("Semana", "Semana", 1, 2025, 1);
        Prestamo prestamo = new Prestamo(revista, socio, HOY);
        when(prestamoRepository.findById(3L)).thenReturn(Optional.of(prestamo));

        PrestamoResponse respuesta = servicioEn(HOY.plusDays(Revista.DIAS_PRESTAMO + 4)).devolver(3L);

        assertThat(respuesta.multa()).isEqualByComparingTo("2000");
        assertThat(revista.getEjemplaresDisponibles()).isEqualTo(1);
    }

    @Test
    void devolverDosVecesLanza409() {
        Prestamo prestamo = new Prestamo(libro, socio, HOY);
        prestamo.devolver(HOY);
        when(prestamoRepository.findById(3L)).thenReturn(Optional.of(prestamo));

        assertThatThrownBy(() -> servicioEn(HOY).devolver(3L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void eliminarSoloPrestamosDevueltos() {
        Prestamo activo = new Prestamo(libro, socio, HOY);
        when(prestamoRepository.findById(3L)).thenReturn(Optional.of(activo));

        assertThatThrownBy(() -> servicioEn(HOY).eliminar(3L)).isInstanceOf(ReglaNegocioException.class);

        activo.devolver(HOY);
        servicioEn(HOY).eliminar(3L);
        verify(prestamoRepository).delete(activo);
    }

    @Test
    void listarYBuscar() {
        Prestamo prestamo = new Prestamo(libro, socio, HOY);
        when(prestamoRepository.findAll()).thenReturn(List.of(prestamo));
        when(prestamoRepository.findByEstado(EstadoPrestamo.DEVUELTO)).thenReturn(List.of());
        when(prestamoRepository.findById(3L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.findById(4L)).thenReturn(Optional.empty());
        PrestamoServiceImpl servicio = servicioEn(HOY);

        assertThat(servicio.listar(null)).hasSize(1);
        assertThat(servicio.listar(EstadoPrestamo.DEVUELTO)).isEmpty();
        assertThat(servicio.buscarPorId(3L).socioNombre()).isEqualTo("Ana Torres");
        assertThatThrownBy(() -> servicio.buscarPorId(4L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
