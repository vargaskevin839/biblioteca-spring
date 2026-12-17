package com.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Material bibliográfico genérico.
 *
 * <ul>
 *   <li><b>Abstracción:</b> clase abstracta; no existe un "material" sin tipo concreto.</li>
 *   <li><b>Encapsulamiento:</b> atributos privados; los ejemplares solo cambian mediante
 *       {@link #prestar()}, {@link #devolver()} y {@link #cambiarEjemplaresTotales(int)},
 *       que protegen las reglas (nunca negativos, nunca más disponibles que totales).</li>
 *   <li><b>Herencia:</b> {@link Libro} y {@link Revista} heredan estado y comportamiento.
 *       En la base de datos se usa la estrategia JOINED: una tabla común y una por subtipo.</li>
 *   <li><b>Polimorfismo:</b> {@link #calcularMulta(long)} usa los métodos abstractos que cada
 *       subclase sobrescribe.</li>
 * </ul>
 */
@Entity
@Table(name = "materiales")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Material implements Prestable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(name = "anio_publicacion", nullable = false)
    private Integer anioPublicacion;

    @Column(name = "ejemplares_totales", nullable = false)
    private Integer ejemplaresTotales;

    @Column(name = "ejemplares_disponibles", nullable = false)
    private Integer ejemplaresDisponibles;

    /**
     * Bloqueo optimista: si dos operaciones modifican el mismo material a la vez,
     * la segunda falla en lugar de sobrescribir el inventario de la primera.
     */
    @Version
    private Long version;

    /** Constructor requerido por JPA. */
    protected Material() {
    }

    protected Material(String titulo, int anioPublicacion, int ejemplaresTotales) {
        this.titulo = titulo;
        this.anioPublicacion = anioPublicacion;
        validarTotalPositivo(ejemplaresTotales);
        this.ejemplaresTotales = ejemplaresTotales;
        this.ejemplaresDisponibles = ejemplaresTotales;
    }

    /** Nombre del tipo de material, por ejemplo "LIBRO". Cada subclase lo define. */
    public abstract String getTipo();

    @Override
    public boolean estaDisponible() {
        return ejemplaresDisponibles > 0;
    }

    @Override
    public void prestar() {
        if (!estaDisponible()) {
            throw new IllegalStateException("No hay ejemplares disponibles de '" + titulo + "'");
        }
        ejemplaresDisponibles--;
    }

    @Override
    public void devolver() {
        if (ejemplaresDisponibles >= ejemplaresTotales) {
            throw new IllegalStateException("Todos los ejemplares de '" + titulo + "' ya están en la biblioteca");
        }
        ejemplaresDisponibles++;
    }

    /**
     * Calcula la multa a partir de los días de retraso.
     * Sobrecarga: existe otra versión que recibe fechas.
     */
    public BigDecimal calcularMulta(long diasRetraso) {
        if (diasRetraso <= 0) {
            return BigDecimal.ZERO;
        }
        return getMultaPorDia().multiply(BigDecimal.valueOf(diasRetraso));
    }

    /**
     * Calcula la multa a partir de la fecha límite y la fecha real de devolución.
     * Sobrecarga de {@link #calcularMulta(long)}: mismo nombre, distintos parámetros.
     */
    public BigDecimal calcularMulta(LocalDate fechaLimite, LocalDate fechaDevolucion) {
        return calcularMulta(ChronoUnit.DAYS.between(fechaLimite, fechaDevolucion));
    }

    /** Ejemplares que están actualmente en manos de socios. */
    public int getEjemplaresPrestados() {
        return ejemplaresTotales - ejemplaresDisponibles;
    }

    /** Actualiza los datos comunes del material. */
    protected void actualizarDatosBase(String nuevoTitulo, int nuevoAnio, int nuevoTotal) {
        this.titulo = nuevoTitulo;
        this.anioPublicacion = nuevoAnio;
        cambiarEjemplaresTotales(nuevoTotal);
    }

    /**
     * Cambia el inventario conservando los ejemplares que están prestados.
     *
     * @throws IllegalStateException si el nuevo total es menor que los ejemplares prestados
     */
    public void cambiarEjemplaresTotales(int nuevoTotal) {
        validarTotalPositivo(nuevoTotal);
        int prestados = getEjemplaresPrestados();
        if (nuevoTotal < prestados) {
            throw new IllegalStateException(
                    "El total no puede ser menor que los " + prestados + " ejemplares prestados");
        }
        this.ejemplaresTotales = nuevoTotal;
        this.ejemplaresDisponibles = nuevoTotal - prestados;
    }

    private static void validarTotalPositivo(int total) {
        if (total < 1) {
            throw new IllegalArgumentException("Debe existir al menos un ejemplar");
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public Integer getEjemplaresTotales() {
        return ejemplaresTotales;
    }

    public Integer getEjemplaresDisponibles() {
        return ejemplaresDisponibles;
    }
}
