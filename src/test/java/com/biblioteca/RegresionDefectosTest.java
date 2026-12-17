package com.biblioteca;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Year;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de regresión de los defectos encontrados en la revisión de código (ver docs/04).
 * Cada prueba falló antes de la corrección y pasa después.
 */
@SpringBootTest(properties = "biblioteca.datos-demo=false")
@AutoConfigureMockMvc
class RegresionDefectosTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("DEF-01: un Content-Type no soportado responde 415, no 500")
    void contentTypeNoSoportadoDevuelve415() throws Exception {
        mockMvc.perform(post("/api/libros").contentType(MediaType.TEXT_PLAIN).content("hola"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
    }

    @Test
    @DisplayName("DEF-02: el email del socio no distingue mayúsculas al verificar duplicados")
    void emailDuplicadoConMayusculasDevuelve409() throws Exception {
        mockMvc.perform(post("/api/socios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Marta Ruiz\",\"documento\":\"55555555\",\"email\":\"marta@correo.com\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/socios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Marta R.\",\"documento\":\"66666666\",\"email\":\"MARTA@Correo.com\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("DEF-03: no se acepta un año de publicación futuro")
    void anioFuturoDevuelve400() throws Exception {
        int anioSiguiente = Year.now().getValue() + 1;
        String libro = """
                {"titulo":"Libro del futuro","autor":"Autor","isbn":"9781234567897",
                 "anioPublicacion":%d,"numeroPaginas":100,"ejemplaresTotales":1}
                """.formatted(anioSiguiente);

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(libro))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.anioPublicacion").exists());
    }

    @Test
    @DisplayName("Estado de préstamo inválido en el filtro responde 400")
    void estadoInvalidoDevuelve400() throws Exception {
        mockMvc.perform(get("/api/prestamos").param("estado", "PERDIDO"))
                .andExpect(status().isBadRequest());
    }
}
