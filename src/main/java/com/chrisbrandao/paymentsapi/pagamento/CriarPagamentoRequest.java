package com.chrisbrandao.paymentsapi.pagamento;

import jakarta.validation.constraints.*;

import java.util.UUID;

public record CriarPagamentoRequest(

        @NotNull(message = "celularId é obrigatório")
        UUID celularId,

        @NotNull(message = "quantidade é obrigatória")
        @Positive(message = "quantidade deve ser maior que zero")
        Integer quantidade,

        @NotBlank(message = "nomeCliente é obrigatório")
        String nomeCliente,

        @NotBlank(message = "emailCliente é obrigatório")
        @Email(message = "emailCliente inválido")
        String emailCliente,

        @NotBlank(message = "documentoCliente é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "documentoCliente deve ter 11 dígitos (CPF sem pontuação)")
        String documentoCliente
) {
}