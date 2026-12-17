package com.biblioteca.controller;

import com.biblioteca.dto.LibroRequest;
import com.biblioteca.dto.LibroResponse;
import com.biblioteca.exception.RecursoDuplicadoException;
import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.service.LibroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import com.biblioteca.model.Libro;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Prueba solo la capa web: el servicio es un mock. */
@WebMvcTest(LibroController.class)
class LibroControllerTest {

    private static final String LIBRO_VALIDO = """
            {"titulo":"Clean Code","autor":"Robert C. Martin","isbn":"9780132350884",
             "anioPublicacion":2008,"numeroPaginas":464,"ejemplaresTotales":2}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LibroService libroService;

    @Test
    void crearLibroValidoDevuelve201ConLocation() throws Exception {
        when(libroService.crear(any(LibroRequest.class))).thenReturn(
                new LibroResponse(1L, "Clean Code", "Robert C. Martin", "9780132350884", 2008, 464, 2, 2, 14));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(LIBRO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/libros/1"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void crearLibroInvalidoDevuelve400ConDetalles() throws Exception {
        String invalido = """
                {"titulo":"","autor":"A","isbn":"123","anioPublicacion":1200,"numeroPaginas":0,"ejemplaresTotales":null}
                """;

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detalles.titulo").exists())
                .andExpect(jsonPath("$.detalles.isbn").exists())
                .andExpect(jsonPath("$.detalles.anioPublicacion").exists())
                .andExpect(jsonPath("$.detalles.numeroPaginas").exists())
                .andExpect(jsonPath("$.detalles.ejemplaresTotales").exists());
    }

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content("{titulo:"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El cuerpo de la petición no es un JSON válido"));
    }

    @Test
    void idNoNumericoDevuelve400() throws Exception {
        mockMvc.perform(get("/api/libros/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void libroInexistenteDevuelve404() throws Exception {
        when(libroService.buscarPorId(99L)).thenThrow(new RecursoNoEncontradoException("Libro", 99L));

        mockMvc.perform(get("/api/libros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Libro con id 99 no existe"))
                .andExpect(jsonPath("$.ruta").value("/api/libros/99"));
    }

    @Test
    void isbnDuplicadoDevuelve409() throws Exception {
        when(libroService.crear(any(LibroRequest.class)))
                .thenThrow(new RecursoDuplicadoException("Ya existe un libro con ISBN 9780132350884"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(LIBRO_VALIDO))
                .andExpect(status().isConflict());
    }

    @Test
    void errorInesperadoDevuelve500SinDetallesInternos() throws Exception {
        when(libroService.listar()).thenThrow(new IllegalStateException("detalle interno secreto"));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensaje").value("Ocurrió un error interno en el servidor"));
    }

    @Test
    void conflictoDeConcurrenciaDevuelve409() throws Exception {
        // DEF-04: dos usuarios modifican el mismo material a la vez
        when(libroService.actualizar(any(Long.class), any(LibroRequest.class)))
                .thenThrow(new ObjectOptimisticLockingFailureException(Libro.class, 1L));

        mockMvc.perform(put("/api/libros/1").contentType(MediaType.APPLICATION_JSON).content(LIBRO_VALIDO))
                .andExpect(status().isConflict());
    }
}
