package com.biblioteca.service.impl;

import com.biblioteca.dto.RevistaRequest;
import com.biblioteca.dto.RevistaResponse;
import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.mapper.BibliotecaMapper;
import com.biblioteca.model.Revista;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.repository.RevistaRepository;
import com.biblioteca.service.RevistaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RevistaServiceImpl extends AbstractMaterialService implements RevistaService {

    private final RevistaRepository revistaRepository;

    public RevistaServiceImpl(RevistaRepository revistaRepository, PrestamoRepository prestamoRepository) {
        super(prestamoRepository);
        this.revistaRepository = revistaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RevistaResponse> listar() {
        return revistaRepository.findAll().stream().map(BibliotecaMapper::aRevistaResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RevistaResponse buscarPorId(Long id) {
        return BibliotecaMapper.aRevistaResponse(obtener(id));
    }

    @Override
    public RevistaResponse crear(RevistaRequest request) {
        Revista revista = new Revista(request.titulo(), request.editorial(), request.numeroEdicion(),
                request.anioPublicacion(), request.ejemplaresTotales());
        return BibliotecaMapper.aRevistaResponse(revistaRepository.save(revista));
    }

    @Override
    public RevistaResponse actualizar(Long id, RevistaRequest request) {
        Revista revista = obtener(id);
        validarNuevoTotal(revista, request.ejemplaresTotales());
        revista.actualizar(request.titulo(), request.editorial(), request.numeroEdicion(),
                request.anioPublicacion(), request.ejemplaresTotales());
        return BibliotecaMapper.aRevistaResponse(revista);
    }

    @Override
    public void eliminar(Long id) {
        Revista revista = obtener(id);
        validarEliminacion(revista);
        revistaRepository.delete(revista);
    }

    private Revista obtener(Long id) {
        return revistaRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Revista", id));
    }
}
