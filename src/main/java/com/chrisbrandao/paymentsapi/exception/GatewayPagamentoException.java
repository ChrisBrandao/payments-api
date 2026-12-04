package com.chrisbrandao.paymentsapi.exception;

public class GatewayPagamentoException extends RuntimeException {

    public GatewayPagamentoException(String mensagem) {
        super(mensagem);
    }
}