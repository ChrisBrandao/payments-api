package com.chrisbrandao.paymentsapi.exception;

import java.time.LocalDateTime;
import java.util.List;

public record RespostaErro(
        int status,
        String erro,
        String mensagem,
        List<String> detalhes,
        LocalDateTime timestamp
) {
    public static RespostaErro de(int status, String erro, String mensagem) {
        return new RespostaErro(status, erro, mensagem, List.of(), LocalDateTime.now());
    }
}