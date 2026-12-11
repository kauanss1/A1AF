package com.a1acarwash.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrdemServicoTest {

    @Test
    void calculaValorTotalPelaSomaDosSubtotais() {
        OrdemServico os = new OrdemServico();

        ItemServico lavagem = new ItemServico();
        lavagem.setQuantidade(2);
        lavagem.setPrecoUnitario(new BigDecimal("30.00"));
        os.addItemServico(lavagem);

        ItemServico cera = new ItemServico();
        cera.setQuantidade(1);
        cera.setPrecoUnitario(new BigDecimal("15.50"));
        os.addItemServico(cera);

        assertEquals(new BigDecimal("75.50"), os.calcularValorTotal());
    }

    @Test
    void permiteCancelarOsAntesDaFinalizacao() {
        for (StatusOS status : new StatusOS[] {
                StatusOS.AGUARDANDO,
                StatusOS.EM_LAVAGEM,
                StatusOS.PRONTO
        }) {
            OrdemServico os = new OrdemServico();
            os.setStatus(status);
            os.cancelar();
            assertEquals(StatusOS.CANCELADO, os.getStatus());
        }
    }

    @Test
    void naoPermiteCancelarOsFinalizada() {
        OrdemServico finalizada = new OrdemServico();
        finalizada.setStatus(StatusOS.FINALIZADO);
        assertThrows(IllegalStateException.class, finalizada::cancelar);
    }
}
