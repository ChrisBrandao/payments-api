package com.chrisbrandao.paymentsapi.celular;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CelularService {

    private final CelularRepository celularRepository;

    public CelularService(CelularRepository celularRepository) {
        this.celularRepository = celularRepository;
    }

    public List<CelularResponse> listar() {
        return celularRepository.findAll(Sort.by("marca", "modelo"))
                .stream()
                .map(CelularResponse::de)
                .toList();
    }
}