package com.biblioteca.service.impl;

import com.biblioteca.dto.LibroRequest;
import com.biblioteca.dto.LibroResponse;
import com.biblioteca.exception.RecursoDuplicadoException;
import com.biblioteca.exception.RecursoNoEncontradoException;
import com.biblioteca.mapper.BibliotecaMapper;
import com.biblioteca.model.Libro;
import com.biblioteca.repository.LibroRepository;
import com.biblioteca.repository.PrestamoRepository;
import com.biblioteca.service.LibroService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LibroServiceImpl extends AbstractMaterialService implements LibroService {

    private final LibroRepository libroRepository;

    /** Inyección de dependencias por constructor (no hace falta @Autowired con un solo constructor). */
    public LibroServiceImpl(LibroRepository libroRepository, PrestamoRepository prestamoRepository) {
        super(prestamoRepository);
        this.libroRepository = libroRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibroResponse> listar() {
        return libroRepository.findAll().stream().map(BibliotecaMapper::aLibroResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LibroResponse buscarPorId(Long id) {
        return BibliotecaMapper.aLibroResponse(obtener(id));
    }

    @Override
    public LibroResponse crear(LibroRequest request) {
        if (libroRepository.existsByIsbn(request.isbn())) {
            throw new RecursoDuplicadoException("Ya existe un libro con ISBN " + request.isbn());
        }
        Libro libro = new Libro(request.titulo(), request.autor(), request.isbn(), request.anioPublicacion(),
                request.numeroPaginas(), request.ejemplaresTotales());
        return BibliotecaMapper.aLibroResponse(libroRepository.save(libro));
    }

    @Override
    public LibroResponse actualizar(Long id, LibroRequest request) {
        Libro libro = obtener(id);
        if (libroRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new RecursoDuplicadoException("Ya existe otro libro con ISBN " + request.isbn());
        }
        validarNuevoTotal(libro, request.ejemplaresTotales());
        libro.actualizar(request.titulo(), request.autor(), request.isbn(), request.anioPublicacion(),
                request.numeroPaginas(), request.ejemplaresTotales());
        return BibliotecaMapper.aLibroResponse(libro);
    }

    @Override
    public void eliminar(Long id) {
        Libro libro = obtener(id);
        validarEliminacion(libro);
        libroRepository.delete(libro);
    }

    private Libro obtener(Long id) {
        return libroRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Libro", id));
    }
}
