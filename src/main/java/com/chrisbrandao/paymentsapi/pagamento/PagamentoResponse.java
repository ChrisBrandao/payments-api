package com.chrisbrandao.paymentsapi.pagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PagamentoResponse(
        UUID id,
        UUID celularId,
        Integer quantidade,
        BigDecimal valor,
        MetodoPagamento metodo,
        StatusPagamento status,
        String nomeCliente,
        String emailCliente,
        String idExterno,
        String codigoPix,
        String motivoFalha,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
    public static PagamentoResponse de(Pagamento pagamento) {
        return new PagamentoResponse(
                pagamento.getId(),
                pagamento.getCelular().getId(),
                pagamento.getQuantidade(),
                pagamento.getValor(),
                pagamento.getMetodo(),
                pagamento.getStatus(),
                pagamento.getNomeCliente(),
                pagamento.getEmailCliente(),
                pagamento.getIdExterno(),
                pagamento.getCodigoPix(),
                pagamento.getMotivoFalha(),
                pagamento.getCriadoEm(),
                pagamento.getAtualizadoEm()
        );
    }
}