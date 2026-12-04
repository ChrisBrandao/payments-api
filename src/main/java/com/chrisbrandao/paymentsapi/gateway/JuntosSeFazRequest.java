package com.chrisbrandao.paymentsapi.gateway;

import java.math.BigDecimal;

public record JuntosSeFazRequest(
        BigDecimal amount,
        String currency,
        String reference,
        String method
) {
}