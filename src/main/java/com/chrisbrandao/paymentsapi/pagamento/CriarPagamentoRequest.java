package com.chrisbrandao.paymentsapi.pagamento;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.util.UUID;

public record CriarPagamentoRequest(

        @Schema(example = "11111111-1111-1111-1111-111111111111")
        @NotNull(message = "celularId é obrigatório")
        UUID celularId,

        @Schema(example = "1")
        @NotNull(message = "quantidade é obrigatória")
        @Positive(message = "quantidade deve ser maior que zero")
        Integer quantidade,

        @Schema(example = "Cliente Teste")
        @NotBlank(message = "nomeCliente é obrigatório")
        String nomeCliente,

        @Schema(example = "teste@email.com")
        @NotBlank(message = "emailCliente é obrigatório")
        @Email(message = "emailCliente inválido")
        String emailCliente,

        @Schema(example = "12345678909")
        @NotBlank(message = "documentoCliente é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "documentoCliente deve ter 11 dígitos")
        String documentoCliente
) {
}
