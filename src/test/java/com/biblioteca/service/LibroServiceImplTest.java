package com.biblioteca.service;

import com.biblioteca.dto.LibroRequest;
import com.biblioteca.dto.LibroResponse;
import com.biblioteca.exception.RecursoDuplicadoException;
import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.exception.ReglaNegocioException;
import com.biblioteca.model.Libro;
import com.biblioteca.repository.LibroRepository;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.service.impl.LibroServiceImpl;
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
class LibroServiceImplTest {

    @Mock
    private LibroRepository libroRepository;
    @Mock
    private PrestamoRepository prestamoRepository;
    @InjectMocks
    private LibroServiceImpl servicio;

    private Libro libro;
    private LibroRequest request;

    @BeforeEach
    void preparar() {
        libro = new Libro("Clean Code", "Robert C. Martin", "9780132350884", 2008, 464, 2);
        ReflectionTestUtils.setField(libro, "id", 1L);
        request = new LibroRequest("Clean Code 2", "Robert C. Martin", "9780132350884", 2009, 470, 3);
    }

    @Test
    void listarDevuelveTodosLosLibros() {
        when(libroRepository.findAll()).thenReturn(List.of(libro));

        assertThat(servicio.listar()).extracting(LibroResponse::isbn).containsExactly("9780132350884");
    }

    @Test
    void buscarPorIdExistente() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));

        assertThat(servicio.buscarPorId(1L).titulo()).isEqualTo("Clean Code");
    }

    @Test
    void buscarPorIdInexistenteLanza404() {
        when(libroRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.buscarPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    void crearGuardaElLibro() {
        when(libroRepository.existsByIsbn(request.isbn())).thenReturn(false);
        when(libroRepository.save(any(Libro.class))).thenAnswer(inv -> inv.getArgument(0));

        LibroResponse respuesta = servicio.crear(request);

        assertThat(respuesta.ejemplaresDisponibles()).isEqualTo(3);
        assertThat(respuesta.diasMaximoPrestamo()).isEqualTo(Libro.DIAS_PRESTAMO);
    }

    @Test
    void crearConIsbnRepetidoLanza409() {
        when(libroRepository.existsByIsbn(request.isbn())).thenReturn(true);

        assertThatThrownBy(() -> servicio.crear(request)).isInstanceOf(RecursoDuplicadoException.class);
        verify(libroRepository, never()).save(any());
    }

    @Test
    void actualizarCambiaLosDatos() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.existsByIsbnAndIdNot(request.isbn(), 1L)).thenReturn(false);

        LibroResponse respuesta = servicio.actualizar(1L, request);

        assertThat(respuesta.titulo()).isEqualTo("Clean Code 2");
        assertThat(respuesta.ejemplaresTotales()).isEqualTo(3);
    }

    @Test
    void actualizarConIsbnDeOtroLibroLanza409() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.existsByIsbnAndIdNot(request.isbn(), 1L)).thenReturn(true);

        assertThatThrownBy(() -> servicio.actualizar(1L, request)).isInstanceOf(RecursoDuplicadoException.class);
    }

    @Test
    void actualizarTotalPorDebajoDeLosPrestadosLanza409() {
        libro.prestar();
        libro.prestar();
        LibroRequest conUnEjemplar = new LibroRequest("Clean Code", "Robert C. Martin", "9780132350884",
                2008, 464, 1);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));

        assertThatThrownBy(() -> servicio.actualizar(1L, conUnEjemplar)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void eliminarSinPrestamos() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(prestamoRepository.existsByMaterialId(1L)).thenReturn(false);

        servicio.eliminar(1L);

        verify(libroRepository).delete(libro);
    }

    @Test
    void eliminarConPrestamosLanza409() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(prestamoRepository.existsByMaterialId(1L)).thenReturn(true);

        assertThatThrownBy(() -> servicio.eliminar(1L)).isInstanceOf(ReglaNegocioException.class);
        verify(libroRepository, never()).delete(any());
    }
}
