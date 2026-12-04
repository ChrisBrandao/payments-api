package com.chrisbrandao.paymentsapi.celular;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/celulares")
@Tag(name = "Celulares")
public class CelularController {

    private final CelularService celularService;

    public CelularController(CelularService celularService) {
        this.celularService = celularService;
    }

    @GetMapping
    @Operation(summary = "Lista os celulares com preço e estoque")
    public List<CelularResponse> listar() {
        return celularService.listar();
    }
}
