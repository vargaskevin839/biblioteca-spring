package com.biblioteca.service.impl;

import com.biblioteca.dto.MaterialResponse;
import com.biblioteca.mapper.BibliotecaMapper;
import com.biblioteca.model.Material;
import com.biblioteca.repository.MaterialRepository;
import com.biblioteca.service.MaterialService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MaterialServiceImpl implements MaterialService {

    private final MaterialRepository materialRepository;

    public MaterialServiceImpl(MaterialRepository materialRepository) {
        this.materialRepository = materialRepository;
    }

    @Override
    public List<MaterialResponse> listar(boolean soloDisponibles) {
        List<Material> materiales = soloDisponibles
                ? materialRepository.findByEjemplaresDisponiblesGreaterThan(0)
                : materialRepository.findAll();
        return materiales.stream().map(BibliotecaMapper::aMaterialResponse).toList();
    }
}
