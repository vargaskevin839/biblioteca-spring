package com.biblioteca.service;

import com.biblioteca.dto.SocioRequest;
import com.biblioteca.dto.SocioResponse;
import com.biblioteca.exception.RecursoDuplicadoException;
import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.exception.ReglaNegocioException;
import com.biblioteca.model.EstadoPrestamo;
import com.biblioteca.model.Socio;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.repository.SocioRepository;
import com.biblioteca.service.impl.SocioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SocioServiceImplTest {

    @Mock
    private SocioRepository socioRepository;
    @Mock
    private PrestamoRepository prestamoRepository;
    @InjectMocks
    private SocioServiceImpl servicio;

    private Socio socio;

    @BeforeEach
    void preparar() {
        socio = new Socio("Ana Torres", "1012345678", "ana@correo.com");
        ReflectionTestUtils.setField(socio, "id", 1L);
    }

    @Test
    void listarYBuscar() {
        when(socioRepository.findAll()).thenReturn(List.of(socio));
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));

        assertThat(servicio.listar()).hasSize(1);
        assertThat(servicio.buscarPorId(1L).email()).isEqualTo("ana@correo.com");
    }

    @Test
    void buscarInexistenteLanza404() {
        when(socioRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.buscarPorId(7L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void crearSocioActivoPorDefecto() {
        when(socioRepository.save(any(Socio.class))).thenAnswer(inv -> inv.getArgument(0));

        SocioResponse creado = servicio.crear(new SocioRequest("Luis Gómez", "1098765432", "luis@correo.com", null));

        assertThat(creado.activo()).isTrue();
    }

    @Test
    void crearSocioInactivo() {
        when(socioRepository.save(any(Socio.class))).thenAnswer(inv -> inv.getArgument(0));

        SocioResponse creado = servicio.crear(new SocioRequest("Luis Gómez", "1098765432", "luis@correo.com", false));

        assertThat(creado.activo()).isFalse();
    }

    @Test
    void crearConDocumentoRepetidoLanza409() {
        when(socioRepository.existsByDocumento("1012345678")).thenReturn(true);

        assertThatThrownBy(() -> servicio.crear(new SocioRequest("Otro", "1012345678", "otro@correo.com", null)))
                .isInstanceOf(RecursoDuplicadoException.class)
                .hasMessageContaining("documento");
    }

    @Test
    void crearConEmailRepetidoLanza409() {
        when(socioRepository.existsByEmail("ana@correo.com")).thenReturn(true);

        assertThatThrownBy(() -> servicio.crear(new SocioRequest("Otra", "1111111", "ana@correo.com", null)))
                .isInstanceOf(RecursoDuplicadoException.class)
                .hasMessageContaining("email");
        verify(socioRepository, never()).save(any());
    }

    @Test
    void actualizarDatosYDesactivar() {
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(prestamoRepository.countBySocioIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(0L);

        SocioResponse respuesta = servicio.actualizar(1L,
                new SocioRequest("Ana María Torres", "1012345678", "ana.maria@correo.com", false));

        assertThat(respuesta.nombre()).isEqualTo("Ana María Torres");
        assertThat(respuesta.activo()).isFalse();
    }

    @Test
    void reactivarSocio() {
        socio.desactivar();
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));

        SocioResponse respuesta = servicio.actualizar(1L,
                new SocioRequest("Ana Torres", "1012345678", "ana@correo.com", true));

        assertThat(respuesta.activo()).isTrue();
    }

    @Test
    void desactivarConPrestamosActivosLanza409() {
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(prestamoRepository.countBySocioIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(1L);

        assertThatThrownBy(() -> servicio.actualizar(1L,
                new SocioRequest("Ana Torres", "1012345678", "ana@correo.com", false)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void actualizarConEmailDeOtroSocioLanza409() {
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(socioRepository.existsByEmailAndIdNot("luis@correo.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> servicio.actualizar(1L,
                new SocioRequest("Ana Torres", "1012345678", "luis@correo.com", null)))
                .isInstanceOf(RecursoDuplicadoException.class);
    }

    @Test
    void actualizarConDocumentoDeOtroSocioLanza409() {
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(socioRepository.existsByDocumentoAndIdNot("2222222", 1L)).thenReturn(true);

        assertThatThrownBy(() -> servicio.actualizar(1L,
                new SocioRequest("Ana Torres", "2222222", "ana@correo.com", null)))
                .isInstanceOf(RecursoDuplicadoException.class);
    }

    @Test
    void eliminarSinPrestamosYConPrestamos() {
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(prestamoRepository.existsBySocioId(1L)).thenReturn(false, true);

        servicio.eliminar(1L);
        verify(socioRepository).delete(socio);

        assertThatThrownBy(() -> servicio.eliminar(1L)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void listarPrestamosDeSocio() {
        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(prestamoRepository.findBySocioId(1L)).thenReturn(List.of());

        assertThat(servicio.listarPrestamos(1L)).isEmpty();
    }
}
