package com.biblioteca.service.impl;

import com.biblioteca.dto.PrestamoResponse;
import com.biblioteca.dto.SocioRequest;
import com.biblioteca.dto.SocioResponse;
import com.biblioteca.exception.RecursoDuplicadoException;
import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.exception.ReglaNegocioException;
import com.biblioteca.mapper.BibliotecaMapper;
import com.biblioteca.model.EstadoPrestamo;
import com.biblioteca.model.Socio;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.repository.SocioRepository;
import com.biblioteca.service.SocioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SocioServiceImpl implements SocioService {

    private final SocioRepository socioRepository;
    private final PrestamoRepository prestamoRepository;

    public SocioServiceImpl(SocioRepository socioRepository, PrestamoRepository prestamoRepository) {
        this.socioRepository = socioRepository;
        this.prestamoRepository = prestamoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SocioResponse> listar() {
        return socioRepository.findAll().stream().map(BibliotecaMapper::aSocioResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SocioResponse buscarPorId(Long id) {
        return BibliotecaMapper.aSocioResponse(obtener(id));
    }

    @Override
    public SocioResponse crear(SocioRequest request) {
        String email = Socio.normalizarEmail(request.email());
        if (socioRepository.existsByDocumento(request.documento())) {
            throw new RecursoDuplicadoException("Ya existe un socio con documento " + request.documento());
        }
        if (socioRepository.existsByEmail(email)) {
            throw new RecursoDuplicadoException("Ya existe un socio con email " + email);
        }
        Socio socio = new Socio(request.nombre(), request.documento(), request.email());
        if (Boolean.FALSE.equals(request.activo())) {
            socio.desactivar();
        }
        return BibliotecaMapper.aSocioResponse(socioRepository.save(socio));
    }

    @Override
    public SocioResponse actualizar(Long id, SocioRequest request) {
        Socio socio = obtener(id);
        if (socioRepository.existsByDocumentoAndIdNot(request.documento(), id)) {
            throw new RecursoDuplicadoException("Ya existe otro socio con documento " + request.documento());
        }
        String email = Socio.normalizarEmail(request.email());
        if (socioRepository.existsByEmailAndIdNot(email, id)) {
            throw new RecursoDuplicadoException("Ya existe otro socio con email " + email);
        }
        socio.actualizar(request.nombre(), request.documento(), request.email());
        cambiarEstado(socio, request.activo());
        return BibliotecaMapper.aSocioResponse(socio);
    }

    @Override
    public void eliminar(Long id) {
        Socio socio = obtener(id);
        if (prestamoRepository.existsBySocioId(id)) {
            throw new ReglaNegocioException("No se puede eliminar al socio porque tiene préstamos registrados; "
                    + "desactívelo en su lugar");
        }
        socioRepository.delete(socio);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrestamoResponse> listarPrestamos(Long socioId) {
        obtener(socioId);
        return prestamoRepository.findBySocioId(socioId).stream().map(BibliotecaMapper::aPrestamoResponse).toList();
    }

    /** Un socio con préstamos activos no se puede desactivar. */
    private void cambiarEstado(Socio socio, Boolean activo) {
        if (activo == null || activo == socio.isActivo()) {
            return;
        }
        if (activo) {
            socio.activar();
            return;
        }
        if (prestamoRepository.countBySocioIdAndEstado(socio.getId(), EstadoPrestamo.ACTIVO) > 0) {
            throw new ReglaNegocioException("No se puede desactivar a un socio con préstamos activos");
        }
        socio.desactivar();
    }

    private Socio obtener(Long id) {
        return socioRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Socio", id));
    }
}
