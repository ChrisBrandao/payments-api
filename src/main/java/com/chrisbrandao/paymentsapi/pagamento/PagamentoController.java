package com.chrisbrandao.paymentsapi.pagamento;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoResponse criar(@RequestBody @Valid CriarPagamentoRequest request) {
        return pagamentoService.criar(request);
    }

    @GetMapping("/{id}")
    public PagamentoResponse buscarPorId(@PathVariable UUID id) {
        return pagamentoService.buscarPorId(id);
    }

    @PostMapping("/{id}/aprovar")
    public PagamentoResponse aprovar(@PathVariable UUID id) {
        return pagamentoService.aprovar(id);
    }

    @PostMapping("/{id}/recusar")
    public PagamentoResponse recusar(@PathVariable UUID id) {
        return pagamentoService.recusar(id);
    }

    @PostMapping("/{id}/expirar")
    public PagamentoResponse expirar(@PathVariable UUID id) {
        return pagamentoService.expirar(id);
    }
}