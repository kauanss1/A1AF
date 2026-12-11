package com.a1acarwash.service;

import com.a1acarwash.domain.TipoServico;
import com.a1acarwash.repository.AgendamentoItemServicoRepository;
import com.a1acarwash.repository.ItemServicoRepository;
import com.a1acarwash.repository.TipoServicoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TipoServicoServiceTest {

    private TipoServicoRepository repository;
    private AgendamentoItemServicoRepository agendamentoItemRepository;
    private ItemServicoRepository itemServicoRepository;
    private TipoServicoService service;

    @BeforeEach
    void setUp() {
        repository = mock(TipoServicoRepository.class);
        agendamentoItemRepository = mock(AgendamentoItemServicoRepository.class);
        itemServicoRepository = mock(ItemServicoRepository.class);
        service = new TipoServicoService(repository, agendamentoItemRepository, itemServicoRepository);
    }

    @Test
    void removeServicoSemAgendamentosOuOrdens() {
        TipoServico tipoServico = new TipoServico();
        tipoServico.setId(5L);
        when(repository.findById(5L)).thenReturn(Optional.of(tipoServico));

        service.remover(5L);

        verify(repository).delete(tipoServico);
    }

    @Test
    void impedeRemoverServicoVinculadoAAgendamento() {
        when(repository.findById(5L)).thenReturn(Optional.of(new TipoServico()));
        when(agendamentoItemRepository.existsByTipoServicoId(5L)).thenReturn(true);

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.remover(5L)
        );

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(repository, never()).delete(org.mockito.ArgumentMatchers.any(TipoServico.class));
    }
}
