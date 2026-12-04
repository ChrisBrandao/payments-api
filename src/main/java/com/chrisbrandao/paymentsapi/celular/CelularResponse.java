package com.chrisbrandao.paymentsapi.celular;

import java.math.BigDecimal;
import java.util.UUID;

public record CelularResponse(
        UUID id,
        String marca,
        String modelo,
        Integer armazenamentoGb,
        BigDecimal preco,
        Integer estoque
) {
    public static CelularResponse de(Celular celular) {
        return new CelularResponse(
                celular.getId(),
                celular.getMarca(),
                celular.getModelo(),
                celular.getArmazenamentoGb(),
                celular.getPreco(),
                celular.getEstoque()
        );
    }
}