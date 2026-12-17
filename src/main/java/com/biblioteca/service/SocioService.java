package com.biblioteca.service;

import com.biblioteca.dto.PrestamoResponse;
import com.biblioteca.dto.SocioRequest;
import com.biblioteca.dto.SocioResponse;

import java.util.List;

public interface SocioService extends CrudService<SocioRequest, SocioResponse, Long> {

    List<PrestamoResponse> listarPrestamos(Long socioId);
}
