package com.biblioteca.service;

import com.biblioteca.dto.RevistaRequest;
import com.biblioteca.dto.RevistaResponse;
import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.exception.ReglaNegocioException;
import com.biblioteca.model.Revista;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.repository.RevistaRepository;
import com.biblioteca.service.impl.RevistaServiceImpl;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RevistaServiceImplTest {

    @Mock
    private RevistaRepository revistaRepository;
    @Mock
    private PrestamoRepository prestamoRepository;
    @InjectMocks
    private RevistaServiceImpl servicio;

    private Revista revista;

    @BeforeEach
    void preparar() {
        revista = new Revista("Semana", "Publicaciones Semana", 2150, 2025, 2);
        ReflectionTestUtils.setField(revista, "id", 5L);
    }

    @Test
    void listarYBuscar() {
        when(revistaRepository.findAll()).thenReturn(List.of(revista));
        when(revistaRepository.findById(5L)).thenReturn(Optional.of(revista));

        assertThat(servicio.listar()).hasSize(1);
        assertThat(servicio.buscarPorId(5L).editorial()).isEqualTo("Publicaciones Semana");
    }

    @Test
    void buscarInexistenteLanza404() {
        when(revistaRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.buscarPorId(9L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void crearYActualizar() {
        when(revistaRepository.save(any(Revista.class))).thenAnswer(inv -> inv.getArgument(0));
        when(revistaRepository.findById(5L)).thenReturn(Optional.of(revista));
        RevistaRequest request = new RevistaRequest("Semana", "Semana S.A.", 2151, 2025, 4);

        RevistaResponse creada = servicio.crear(request);
        RevistaResponse actualizada = servicio.actualizar(5L, request);

        assertThat(creada.diasMaximoPrestamo()).isEqualTo(Revista.DIAS_PRESTAMO);
        assertThat(actualizada.numeroEdicion()).isEqualTo(2151);
        assertThat(actualizada.ejemplaresDisponibles()).isEqualTo(4);
    }

    @Test
    void eliminarSinPrestamosYConPrestamos() {
        when(revistaRepository.findById(5L)).thenReturn(Optional.of(revista));
        when(prestamoRepository.existsByMaterialId(5L)).thenReturn(false, true);

        servicio.eliminar(5L);
        verify(revistaRepository).delete(revista);

        assertThatThrownBy(() -> servicio.eliminar(5L)).isInstanceOf(ReglaNegocioException.class);
    }
}
