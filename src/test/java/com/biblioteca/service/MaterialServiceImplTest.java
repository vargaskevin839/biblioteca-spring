package com.biblioteca.service;

import com.biblioteca.dto.MaterialResponse;
import com.biblioteca.model.Libro;
import com.biblioteca.model.Revista;
import com.biblioteca.repository.MaterialRepository;
import com.biblioteca.service.impl.MaterialServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaterialServiceImplTest {

    @Mock
    private MaterialRepository materialRepository;
    @InjectMocks
    private MaterialServiceImpl servicio;

    @Test
    void listarTodoElCatalogoMezclaTipos() {
        when(materialRepository.findAll()).thenReturn(List.of(
                new Libro("Clean Code", "Robert C. Martin", "9780132350884", 2008, 464, 1),
                new Revista("Semana", "Semana", 1, 2025, 1)));

        assertThat(servicio.listar(false)).extracting(MaterialResponse::tipo).containsExactly("LIBRO", "REVISTA");
    }

    @Test
    void listarSoloDisponibles() {
        when(materialRepository.findByEjemplaresDisponiblesGreaterThan(0)).thenReturn(List.of());

        assertThat(servicio.listar(true)).isEmpty();
    }
}
