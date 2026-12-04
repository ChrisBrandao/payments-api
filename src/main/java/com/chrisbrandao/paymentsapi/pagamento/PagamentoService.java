package com.chrisbrandao.paymentsapi.pagamento;

import com.chrisbrandao.paymentsapi.celular.Celular;
import com.chrisbrandao.paymentsapi.celular.CelularRepository;
import com.chrisbrandao.paymentsapi.exception.EstoqueInsuficienteException;
import com.chrisbrandao.paymentsapi.exception.GatewayPagamentoException;
import com.chrisbrandao.paymentsapi.exception.RecursoNaoEncontradoException;
import com.chrisbrandao.paymentsapi.exception.TransicaoStatusInvalidaException;
import com.chrisbrandao.paymentsapi.gateway.JuntosSeFazClient;
import com.chrisbrandao.paymentsapi.gateway.JuntosSeFazResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final CelularRepository celularRepository;
    private final JuntosSeFazClient juntosSeFazClient;

    public PagamentoService(PagamentoRepository pagamentoRepository,
                            CelularRepository celularRepository,
                            JuntosSeFazClient juntosSeFazClient) {
        this.pagamentoRepository = pagamentoRepository;
        this.celularRepository = celularRepository;
        this.juntosSeFazClient = juntosSeFazClient;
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

        // Cria a cobrança Pix no gateway. Se falhar, o pagamento fica registrado como FALHOU.
        try {
            JuntosSeFazResponse resposta = juntosSeFazClient.criarCobranca(salvo.getValor(), salvo.getId().toString());
            salvo.setIdExterno(resposta.id());
            salvo.setCodigoPix(resposta.pixCode());
        } catch (GatewayPagamentoException e) {
            salvo.setStatus(StatusPagamento.FALHOU);
            salvo.setMotivoFalha(e.getMessage());
        }

        return PagamentoResponse.de(salvo);
    }

    @Transactional(readOnly = true)
    public PagamentoResponse buscarPorId(UUID id) {
        return PagamentoResponse.de(buscar(id));
    }

    @Transactional
    public PagamentoResponse aprovar(UUID id) {
        Pagamento pagamento = buscarPendente(id);
        juntosSeFazClient.executarAcao(pagamento.getIdExterno(), "approve");

        // Só baixa o estoque quando o pagamento é aprovado
        Celular celular = pagamento.getCelular();
        if (celular.getEstoque() < pagamento.getQuantidade()) {
            throw new EstoqueInsuficienteException("Estoque insuficiente para o celular " + celular.getModelo());
        }
        celular.setEstoque(celular.getEstoque() - pagamento.getQuantidade());

        pagamento.setStatus(StatusPagamento.PAGO);
        return PagamentoResponse.de(pagamentoRepository.saveAndFlush(pagamento));
    }

    @Transactional
    public PagamentoResponse recusar(UUID id) {
        Pagamento pagamento = buscarPendente(id);
        juntosSeFazClient.executarAcao(pagamento.getIdExterno(), "decline");
        pagamento.setStatus(StatusPagamento.FALHOU);
        pagamento.setMotivoFalha("Pagamento recusado pelo gateway");
        return PagamentoResponse.de(pagamentoRepository.saveAndFlush(pagamento));
    }

    @Transactional
    public PagamentoResponse expirar(UUID id) {
        Pagamento pagamento = buscarPendente(id);
        juntosSeFazClient.executarAcao(pagamento.getIdExterno(), "expire");
        pagamento.setStatus(StatusPagamento.EXPIRADO);
        return PagamentoResponse.de(pagamentoRepository.saveAndFlush(pagamento));
    }

    private Pagamento buscar(UUID id) {
        return pagamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento não encontrado: " + id));
    }

    // Só pagamentos PENDENTES podem mudar de status
    private Pagamento buscarPendente(UUID id) {
        Pagamento pagamento = buscar(id);
        if (pagamento.getStatus() != StatusPagamento.PENDENTE) {
            throw new TransicaoStatusInvalidaException("Pagamento já está " + pagamento.getStatus());
        }
        return pagamento;
    }
}