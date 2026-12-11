package com.a1acarwash.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class LavadorAtendenteTest {

    private OrdemServico criarOsPronta() {
        OrdemServico os = new OrdemServico();
        os.setStatus(StatusOS.PRONTO);

        TipoServico tipo = new TipoServico();
        tipo.setDescricao("Lavagem Simples");
        tipo.setPrecoBase(new BigDecimal("50.00"));
        tipo.setDuracaoMin(30);
        tipo.setAtivo(true);

        ItemServico item = new ItemServico();
        item.setQuantidade(1);
        item.setPrecoUnitario(new BigDecimal("50.00"));
        item.setTipoServico(tipo);
        os.addItemServico(item);

        return os;
    }

    /**
     * UC06: Registrar pagamento via DINHEIRO deve aprovar diretamente no dominio.
     */
    @Test
    void registrarPagamentoDinheiroAprovaDiretamente() {
        LavadorAtendente lavador = new LavadorAtendente();
        OrdemServico os = criarOsPronta();

        String recibo = lavador.registrarPagamento(os, FormaPagamento.DINHEIRO);

        assertNotNull(recibo);
        assertFalse(recibo.isEmpty(), "Recibo deve ser gerado para pagamento aprovado");
        assertEquals(StatusOS.FINALIZADO, os.getStatus());
        assertNotNull(os.getPagamento());
        assertEquals(StatusPagamento.APROVADO, os.getPagamento().getStatus());
    }

    /**
     * UC06: Registrar pagamento via PIX deve aprovar diretamente no dominio.
     */
    @Test
    void registrarPagamentoPixAprovaDiretamente() {
        LavadorAtendente lavador = new LavadorAtendente();
        OrdemServico os = criarOsPronta();

        String recibo = lavador.registrarPagamento(os, FormaPagamento.PIX);

        assertFalse(recibo.isEmpty());
        assertEquals(StatusOS.FINALIZADO, os.getStatus());
    }

    /**
     * UC06: Registrar pagamento via CARTAO retorna vazio (precisa do gateway no servico).
     */
    @Test
    void registrarPagamentoCartaoRetornaVazioAguardandoGateway() {
        LavadorAtendente lavador = new LavadorAtendente();
        OrdemServico os = criarOsPronta();

        String recibo = lavador.registrarPagamento(os, FormaPagamento.CARTAO_CREDITO);

        // Dominio nao aprova cartao, retorna vazio; servico faz o restante via gateway
        assertEquals("", recibo);
        // Status nao finalizado ainda (cartao precisa do gateway)
        assertNotEquals(StatusOS.FINALIZADO, os.getStatus());
    }

    @Test
    void registrarPagamentoOsNaoValidaSeNaoEstiverPronta() {
        LavadorAtendente lavador = new LavadorAtendente();
        OrdemServico osAguardando = new OrdemServico();
        osAguardando.setStatus(StatusOS.AGUARDANDO);

        assertThrows(IllegalStateException.class,
                () -> lavador.registrarPagamento(osAguardando, FormaPagamento.DINHEIRO));
    }

    @Test
    void registrarPagamentoOsNulaLancaExcecao() {
        LavadorAtendente lavador = new LavadorAtendente();

        assertThrows(IllegalArgumentException.class,
                () -> lavador.registrarPagamento(null, FormaPagamento.DINHEIRO));
    }

    @Test
    void consultarStatusOsRetornaStatusCorreto() {
        LavadorAtendente lavador = new LavadorAtendente();
        OrdemServico os = new OrdemServico();
        os.setStatus(StatusOS.EM_LAVAGEM);

        StatusOS status = lavador.consultarStatusOS(os);

        assertEquals(StatusOS.EM_LAVAGEM, status);
    }

    @Test
    void consultarHistoricoClienteNuloLancaExcecao() {
        LavadorAtendente lavador = new LavadorAtendente();

        assertThrows(IllegalArgumentException.class,
                () -> lavador.consultarHistorico(null));
    }
}
