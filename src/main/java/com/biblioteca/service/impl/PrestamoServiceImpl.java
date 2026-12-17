package com.biblioteca.service.impl;

import com.biblioteca.dto.PrestamoRequest;
import com.biblioteca.dto.PrestamoResponse;
import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.exception.ReglaNegocioException;
import com.biblioteca.mapper.BibliotecaMapper;
import com.biblioteca.model.EstadoPrestamo;
import com.biblioteca.model.Material;
import com.biblioteca.model.Prestamo;
import com.biblioteca.model.Socio;
import com.biblioteca.repository.MaterialRepository;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.repository.SocioRepository;
import com.biblioteca.service.PrestamoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Reglas de negocio de los préstamos:
 * <ol>
 *   <li>El socio debe estar activo.</li>
 *   <li>Un socio puede tener como máximo {@value #MAX_PRESTAMOS_ACTIVOS} préstamos activos.</li>
 *   <li>Debe haber ejemplares disponibles del material.</li>
 *   <li>La devolución calcula la multa según el tipo de material.</li>
 *   <li>Solo se eliminan préstamos ya devueltos.</li>
 * </ol>
 */
@Service
@Transactional
public class PrestamoServiceImpl implements PrestamoService {

    public static final int MAX_PRESTAMOS_ACTIVOS = 3;

    private final PrestamoRepository prestamoRepository;
    private final SocioRepository socioRepository;
    private final MaterialRepository materialRepository;
    /** Reloj inyectado: permite fijar "hoy" en las pruebas. */
    private final Clock clock;

    public PrestamoServiceImpl(PrestamoRepository prestamoRepository, SocioRepository socioRepository,
                               MaterialRepository materialRepository, Clock clock) {
        this.prestamoRepository = prestamoRepository;
        this.socioRepository = socioRepository;
        this.materialRepository = materialRepository;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrestamoResponse> listar(EstadoPrestamo estado) {
        List<Prestamo> prestamos = estado == null
                ? prestamoRepository.findAll()
                : prestamoRepository.findByEstado(estado);
        return prestamos.stream().map(BibliotecaMapper::aPrestamoResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PrestamoResponse buscarPorId(Long id) {
        return BibliotecaMapper.aPrestamoResponse(obtener(id));
    }

    @Override
    public PrestamoResponse prestar(PrestamoRequest request) {
        Socio socio = socioRepository.findById(request.socioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Socio", request.socioId()));
        Material material = materialRepository.findById(request.materialId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Material", request.materialId()));

        if (!socio.isActivo()) {
            throw new ReglaNegocioException("El socio " + socio.getNombre() + " está inactivo");
        }
        if (prestamoRepository.countBySocioIdAndEstado(socio.getId(), EstadoPrestamo.ACTIVO)
                >= MAX_PRESTAMOS_ACTIVOS) {
            throw new ReglaNegocioException("El socio ya tiene el máximo de " + MAX_PRESTAMOS_ACTIVOS
                    + " préstamos activos");
        }
        if (!material.estaDisponible()) {
            throw new ReglaNegocioException("No hay ejemplares disponibles de '" + material.getTitulo() + "'");
        }

        Prestamo prestamo = new Prestamo(material, socio, LocalDate.now(clock));
        return BibliotecaMapper.aPrestamoResponse(prestamoRepository.save(prestamo));
    }

    @Override
    public PrestamoResponse devolver(Long id) {
        Prestamo prestamo = obtener(id);
        if (prestamo.estaDevuelto()) {
            throw new ReglaNegocioException("El préstamo " + id + " ya fue devuelto");
        }
        prestamo.devolver(LocalDate.now(clock));
        return BibliotecaMapper.aPrestamoResponse(prestamo);
    }

    @Override
    public void eliminar(Long id) {
        Prestamo prestamo = obtener(id);
        if (!prestamo.estaDevuelto()) {
            throw new ReglaNegocioException("No se puede eliminar un préstamo activo; registre primero la devolución");
        }
        prestamoRepository.delete(prestamo);
    }

    private Prestamo obtener(Long id) {
        return prestamoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Préstamo", id));
    }
}
