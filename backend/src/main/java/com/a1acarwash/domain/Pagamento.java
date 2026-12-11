package com.a1acarwash.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "pagamento")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false)
    private FormaPagamento formaPagamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPagamento status = StatusPagamento.PENDENTE;

    @Column(name = "data_pagamento")
    private LocalDateTime dataPagamento;

    @Column(name = "dados_pagamento_criptografados", length = 2048)
    private String dadosPagamentoCriptografados;

    /**
     * Processa o pagamento conforme a forma escolhida, conforme UC06 / Dicionario de Dados (Secao 6.2).
     * Para DINHEIRO e PIX: aprova diretamente, grava dataPagamento e retorna true.
     * Para cartao: retorna false (aprovacao depende da operadora, gerenciada pelo servico).
     * Se ja APROVADO, retorna false (nao reprocessar).
     *
     * @return true se aprovado pelo dominio (dinheiro/pix); false se requer operadora (cartao) ou ja aprovado
     */
    public boolean processar() {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor de pagamento invalido.");
        }
        if (status == StatusPagamento.APROVADO) {
            return false;
        }
        if (formaPagamento == FormaPagamento.DINHEIRO || formaPagamento == FormaPagamento.PIX) {
            status = StatusPagamento.APROVADO;
            dataPagamento = java.time.LocalDateTime.now();
            return true;
        }
        // CARTAO_CREDITO / CARTAO_DEBITO: aguarda autorizacao da operadora (servico)
        return false;
    }

    public String gerarRecibo() {
        if (status != StatusPagamento.APROVADO) {
            throw new IllegalStateException("Somente pagamento aprovado gera comprovante.");
        }
        return "Comprovante A1A - pagamento #" + id + " - R$ " + valor;
    }
}
