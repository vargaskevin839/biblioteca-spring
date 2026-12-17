package com.biblioteca;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Flujo completo contra H2: arranca toda la aplicación (controller + service + repository).
 */
@SpringBootTest(properties = "biblioteca.datos-demo=false")
@AutoConfigureMockMvc
class BibliotecaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    private long crear(String ruta, String json) throws Exception {
        String respuesta = mockMvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode nodo = objectMapper.readTree(respuesta);
        return nodo.get("id").asLong();
    }

    @Test
    void flujoCompletoDePrestamoYDevolucion() throws Exception {
        long socioId = crear("/api/socios",
                "{\"nombre\":\"Ana Torres\",\"documento\":\"1012345678\",\"email\":\"ana@correo.com\"}");
        long libroId = crear("/api/libros", """
                {"titulo":"Effective Java","autor":"Joshua Bloch","isbn":"9780134685991",
                 "anioPublicacion":2018,"numeroPaginas":412,"ejemplaresTotales":1}
                """);
        crear("/api/revistas", """
                {"titulo":"Semana","editorial":"Publicaciones Semana","numeroEdicion":2150,
                 "anioPublicacion":2025,"ejemplaresTotales":1}
                """);

        // El catálogo devuelve ambos tipos con sus reglas propias
        mockMvc.perform(get("/api/materiales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[?(@.tipo=='LIBRO')].diasMaximoPrestamo").value(14))
                .andExpect(jsonPath("$[?(@.tipo=='REVISTA')].diasMaximoPrestamo").value(5));

        String prestamo = "{\"socioId\":" + socioId + ",\"materialId\":" + libroId + "}";
        long prestamoId = crear("/api/prestamos", prestamo);

        // Sin ejemplares: segundo préstamo rechazado
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content(prestamo))
                .andExpect(status().isConflict());

        // Con préstamos registrados el libro no se elimina
        mockMvc.perform(delete("/api/libros/" + libroId)).andExpect(status().isConflict());

        // Un préstamo activo no se elimina
        mockMvc.perform(delete("/api/prestamos/" + prestamoId)).andExpect(status().isConflict());

        mockMvc.perform(put("/api/prestamos/" + prestamoId + "/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"))
                .andExpect(jsonPath("$.multa").value(0));

        mockMvc.perform(get("/api/libros/" + libroId))
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(1));

        mockMvc.perform(get("/api/socios/" + socioId + "/prestamos"))
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(delete("/api/prestamos/" + prestamoId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/libros/" + libroId)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/libros/" + libroId)).andExpect(status().isNotFound());
    }

    @Test
    void socioConEmailRepetidoDevuelve409() throws Exception {
        crear("/api/socios", "{\"nombre\":\"Luis Gómez\",\"documento\":\"1098765432\",\"email\":\"luis@correo.com\"}");

        mockMvc.perform(post("/api/socios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Otro Luis\",\"documento\":\"2098765432\",\"email\":\"luis@correo.com\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void rutaInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/no-existe")).andExpect(status().isNotFound());
    }

    @Test
    void documentacionOpenApiDisponible() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("API Biblioteca"));
    }
}
