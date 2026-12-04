package com.chrisbrandao.paymentsapi.gateway;

import com.fasterxml.jackson.annotation.JsonProperty;

public record JuntosSeFazResponse(
        String id,
        String status,
        @JsonProperty("pix_code") String pixCode
) {
}