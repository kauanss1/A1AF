package com.a1acarwash.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PagamentoTest {

    @Test
    void processarDinheiroAprovaDiretamente() {
        Pagamento p = new Pagamento();
        p.setValor(new BigDecimal("100.00"));
        p.setFormaPagamento(FormaPagamento.DINHEIRO);
        p.setStatus(StatusPagamento.PENDENTE);

        boolean resultado = p.processar();

        assertTrue(resultado);
        assertEquals(StatusPagamento.APROVADO, p.getStatus());
        assertNotNull(p.getDataPagamento());
    }

    @Test
    void processarPixAprovaDiretamente() {
        Pagamento p = new Pagamento();
        p.setValor(new BigDecimal("50.00"));
        p.setFormaPagamento(FormaPagamento.PIX);
        p.setStatus(StatusPagamento.PENDENTE);

        boolean resultado = p.processar();

        assertTrue(resultado);
        assertEquals(StatusPagamento.APROVADO, p.getStatus());
    }

    @Test
    void processarCartaoCreditoRetornaFalseEsperandoGateway() {
        Pagamento p = new Pagamento();
        p.setValor(new BigDecimal("200.00"));
        p.setFormaPagamento(FormaPagamento.CARTAO_CREDITO);
        p.setStatus(StatusPagamento.PENDENTE);

        boolean resultado = p.processar();

        assertFalse(resultado);
        assertEquals(StatusPagamento.PENDENTE, p.getStatus());
    }

    @Test
    void processarCartaoDebitoRetornaFalse() {
        Pagamento p = new Pagamento();
        p.setValor(new BigDecimal("80.00"));
        p.setFormaPagamento(FormaPagamento.CARTAO_DEBITO);
        p.setStatus(StatusPagamento.PENDENTE);

        boolean resultado = p.processar();

        assertFalse(resultado);
    }

    @Test
    void processarJaAprovadoRetornaFalseSemReprocessar() {
        Pagamento p = new Pagamento();
        p.setValor(new BigDecimal("60.00"));
        p.setFormaPagamento(FormaPagamento.DINHEIRO);
        p.setStatus(StatusPagamento.APROVADO);

        boolean resultado = p.processar();

        assertFalse(resultado);
        assertEquals(StatusPagamento.APROVADO, p.getStatus());
    }

    @Test
    void processarValorInvalidoLancaExcecao() {
        Pagamento p = new Pagamento();
        p.setValor(BigDecimal.ZERO);
        p.setFormaPagamento(FormaPagamento.DINHEIRO);

        assertThrows(IllegalArgumentException.class, p::processar);
    }

    @Test
    void gerarReciboAposAprovacaoRetornaTexto() {
        Pagamento p = new Pagamento();
        p.setValor(new BigDecimal("120.00"));
        p.setFormaPagamento(FormaPagamento.PIX);
        p.setStatus(StatusPagamento.PENDENTE);
        p.processar();

        String recibo = p.gerarRecibo();

        assertNotNull(recibo);
        assertTrue(recibo.contains("A1A"));
        assertTrue(recibo.contains("120.00"));
    }

    @Test
    void gerarReciboSemAprovacaoLancaExcecao() {
        Pagamento p = new Pagamento();
        p.setValor(new BigDecimal("100.00"));
        p.setFormaPagamento(FormaPagamento.CARTAO_CREDITO);
        p.setStatus(StatusPagamento.PENDENTE);

        assertThrows(IllegalStateException.class, p::gerarRecibo);
    }
}
