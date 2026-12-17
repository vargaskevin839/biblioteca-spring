package com.biblioteca.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Beans generales de la aplicación. */
@Configuration
public class AppConfig {

    /** Reloj del sistema; en las pruebas se reemplaza por uno fijo. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    /** Información que muestra Swagger UI. */
    @Bean
    public OpenAPI bibliotecaOpenApi() {
        return new OpenAPI().info(new Info()
                .title("API Biblioteca")
                .version("1.0.0")
                .description("Gestión de libros, revistas, socios y préstamos. "
                        + "Proyecto del plan de mejoramiento POO con Java y Spring Boot."));
    }
}
