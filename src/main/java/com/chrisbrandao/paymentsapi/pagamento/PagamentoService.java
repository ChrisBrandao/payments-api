package com.chrisbrandao.paymentsapi.pagamento;

import com.chrisbrandao.paymentsapi.celular.Celular;
import com.chrisbrandao.paymentsapi.celular.CelularRepository;
import com.chrisbrandao.paymentsapi.exception.EstoqueInsuficienteException;
import com.chrisbrandao.paymentsapi.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final CelularRepository celularRepository;

    public PagamentoService(PagamentoRepository pagamentoRepository, CelularRepository celularRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.celularRepository = celularRepository;
    }

    @Transactional
    public PagamentoResponse criar(CriarPagamentoRequest request) {
        Celular celular = celularRepository.findById(request.celularId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Celular não encontrado: " + request.celularId()));

        if (celular.getEstoque() < request.quantidade()) {
            throw new EstoqueInsuficienteException("Estoque insuficiente para o celular " + celular.getModelo());
        }

        Pagamento pagamento = new Pagamento();
        pagamento.setCelular(celular);
        pagamento.setQuantidade(request.quantidade());
        pagamento.setValor(celular.getPreco().multiply(BigDecimal.valueOf(request.quantidade())));
        pagamento.setMetodo(MetodoPagamento.PIX);
        pagamento.setStatus(StatusPagamento.PENDENTE);
        pagamento.setNomeCliente(request.nomeCliente());
        pagamento.setEmailCliente(request.emailCliente());
        pagamento.setDocumentoCliente(request.documentoCliente());

        Pagamento salvo = pagamentoRepository.save(pagamento);
        return PagamentoResponse.de(salvo);
    }

    @Transactional(readOnly = true)
    public PagamentoResponse buscarPorId(UUID id) {
        Pagamento pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento não encontrado: " + id));
        return PagamentoResponse.de(pagamento);
    }
}