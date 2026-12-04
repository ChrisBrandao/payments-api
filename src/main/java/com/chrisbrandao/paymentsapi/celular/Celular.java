package com.chrisbrandao.paymentsapi.celular;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "celulares")
public class Celular {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String marca;
    private String modelo;

    @Column(name = "armazenamento_gb")
    private Integer armazenamentoGb;

    private BigDecimal preco;
    private Integer estoque;

    // getters e setters


    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Integer getArmazenamentoGb() {
        return armazenamentoGb;
    }

    public void setArmazenamentoGb(Integer armazenamentoGb) {
        this.armazenamentoGb = armazenamentoGb;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Integer getEstoque() {
        return estoque;
    }

    public void setEstoque(Integer estoque) {
        this.estoque = estoque;
    }
}