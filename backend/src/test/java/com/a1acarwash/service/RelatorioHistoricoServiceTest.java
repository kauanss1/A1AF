package com.a1acarwash.service;

import com.a1acarwash.domain.ItemServico;
import com.a1acarwash.domain.OrdemServico;
import com.a1acarwash.domain.StatusOS;
import com.a1acarwash.domain.TipoServico;
import com.a1acarwash.repository.LavadorAtendenteRepository;
import com.a1acarwash.repository.OrdemServicoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RelatorioHistoricoServiceTest {

    private OrdemServicoRepository ordemServicoRepository;
    private RelatorioHistoricoService service;

    @BeforeEach
    void setUp() {
        ordemServicoRepository = mock(OrdemServicoRepository.class);
        service = new RelatorioHistoricoService(
                ordemServicoRepository,
                mock(LavadorAtendenteRepository.class)
        );
    }

    @Test
    void listaServicosRealizadosSemFiltroDeData() {
        OrdemServico ordem = new OrdemServico();
        ordem.setStatus(StatusOS.FINALIZADO);
        ItemServico item = new ItemServico();
        TipoServico tipo = new TipoServico();
        tipo.setId(1L);
        tipo.setDescricao("Lavagem simples");
        item.setTipoServico(tipo);
        item.setQuantidade(2);
        item.setPrecoUnitario(new BigDecimal("40.00"));
        ordem.addItemServico(item);
        when(ordemServicoRepository.findByStatusAndDataHoraLessThanEqual(
                eq(StatusOS.FINALIZADO),
                any(LocalDateTime.class)
        )).thenReturn(List.of(ordem));

        var resposta = service.servicosRealizados(null, null);

        assertEquals(1, resposta.size());
        assertEquals(2, resposta.get(0).quantidade());
        assertEquals(new BigDecimal("80.00"), resposta.get(0).faturamento());
        verify(ordemServicoRepository).findByStatusAndDataHoraLessThanEqual(
                eq(StatusOS.FINALIZADO),
                any(LocalDateTime.class)
        );
    }
}
