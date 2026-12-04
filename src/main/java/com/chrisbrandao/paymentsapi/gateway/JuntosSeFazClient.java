package com.chrisbrandao.paymentsapi.gateway;

import com.chrisbrandao.paymentsapi.exception.GatewayPagamentoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.time.Duration;

@Component
public class JuntosSeFazClient {

    private final RestClient restClient;

    public JuntosSeFazClient(@Value("${juntosefaz.base-url}") String baseUrl,
                             @Value("${juntosefaz.token}") String token) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .requestFactory(factory)
                .build();
    }

    public JuntosSeFazResponse criarCobranca(BigDecimal valor, String referencia) {
        JuntosSeFazRequest body = new JuntosSeFazRequest(valor, "BRL", referencia, "pix");
        try {
            return restClient.post()
                    .uri("/payments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JuntosSeFazResponse.class);
        } catch (RestClientException e) {
            throw new GatewayPagamentoException("Erro ao criar cobrança no gateway: " + e.getMessage());
        }
    }

    // acao: "approve", "decline" ou "expire"
    public JuntosSeFazResponse executarAcao(String idExterno, String acao) {
        try {
            return restClient.post()
                    .uri("/payments/{id}/{acao}", idExterno, acao)
                    .retrieve()
                    .body(JuntosSeFazResponse.class);
        } catch (RestClientException e) {
            throw new GatewayPagamentoException("Erro ao executar '" + acao + "' no gateway: " + e.getMessage());
        }
    }
}