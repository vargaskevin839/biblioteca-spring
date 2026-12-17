package com.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Persona inscrita en la biblioteca que puede pedir materiales prestados.
 */
@Entity
@Table(name = "socios")
public class Socio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 12)
    private String documento;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private boolean activo = true;

    /** Relación uno a muchos: un socio tiene muchos préstamos. */
    @OneToMany(mappedBy = "socio")
    private List<Prestamo> prestamos = new ArrayList<>();

    protected Socio() {
    }

    public Socio(String nombre, String documento, String email) {
        this.nombre = nombre;
        this.documento = documento;
        this.email = normalizarEmail(email);
    }

    /**
     * Los correos no distinguen mayúsculas: se guardan en minúsculas y sin espacios
     * para que la verificación de duplicados sea confiable.
     */
    public static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    /** Actualiza los datos de contacto del socio. */
    public void actualizar(String nuevoNombre, String nuevoDocumento, String nuevoEmail) {
        this.nombre = nuevoNombre;
        this.documento = nuevoDocumento;
        this.email = normalizarEmail(nuevoEmail);
    }

    public void activar() {
        this.activo = true;
    }

    public void desactivar() {
        this.activo = false;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDocumento() {
        return documento;
    }

    public String getEmail() {
        return email;
    }

    public boolean isActivo() {
        return activo;
    }

    /** Devuelve una vista de solo lectura para que nadie modifique la lista desde fuera. */
    public List<Prestamo> getPrestamos() {
        return Collections.unmodifiableList(prestamos);
    }
}
