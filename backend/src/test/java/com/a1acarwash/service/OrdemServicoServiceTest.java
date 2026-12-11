package com.a1acarwash.service;

import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.LavadorAtendente;
import com.a1acarwash.domain.OrdemServico;
import com.a1acarwash.domain.StatusFuncionario;
import com.a1acarwash.domain.StatusOS;
import com.a1acarwash.domain.Veiculo;
import com.a1acarwash.repository.LavadorAtendenteRepository;
import com.a1acarwash.repository.OrdemServicoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrdemServicoServiceTest {

    private OrdemServicoRepository ordemServicoRepository;
    private LavadorAtendenteRepository lavadorRepository;
    private OrdemServicoService service;

    @BeforeEach
    void setUp() {
        ordemServicoRepository = mock(OrdemServicoRepository.class);
        lavadorRepository = mock(LavadorAtendenteRepository.class);
        service = new OrdemServicoService(
                ordemServicoRepository,
                lavadorRepository
        );
    }

    @Test
    void lavadorAceitaOsPendenteDaFilaEIniciaOServico() {
        OrdemServico os = ordemAguardando();
        LavadorAtendente lavador = lavadorDisponivel(41L);
        when(ordemServicoRepository.findById(12L)).thenReturn(Optional.of(os));
        when(lavadorRepository.findById(41L)).thenReturn(Optional.of(lavador));
        when(ordemServicoRepository.save(os)).thenReturn(os);

        var response = service.aceitarDaFila(12L, 41L);

        assertEquals(StatusOS.EM_LAVAGEM, response.status());
        assertEquals(41L, response.lavadorAtendenteId());
        assertEquals(StatusFuncionario.OCUPADO, lavador.getStatus());
    }

    @Test
    void somenteOLavadorResponsavelPodeConcluirAOrdem() {
        OrdemServico os = ordemAguardando();
        LavadorAtendente responsavel = lavadorDisponivel(41L);
        os.setLavadorAtendente(responsavel);
        os.setStatus(StatusOS.EM_LAVAGEM);
        when(ordemServicoRepository.findById(12L)).thenReturn(Optional.of(os));
        when(ordemServicoRepository.save(os)).thenReturn(os);

        var response = service.concluirComoLavador(12L, 41L);

        assertEquals(StatusOS.PRONTO, response.status());
        var erro = assertThrows(
                ResponseStatusException.class,
                () -> service.concluirComoLavador(12L, 42L)
        );
        assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
    }

    private OrdemServico ordemAguardando() {
        Cliente cliente = new Cliente();
        cliente.setId(7L);
        cliente.setNome("Cliente de teste");
        Veiculo veiculo = new Veiculo();
        veiculo.setId(8L);
        veiculo.setPlaca("ABC1D23");
        veiculo.setModelo("Onix");
        OrdemServico os = new OrdemServico();
        os.setId(12L);
        os.setDataHora(LocalDateTime.now().plusDays(1));
        os.setCliente(cliente);
        os.setVeiculo(veiculo);
        os.setStatus(StatusOS.AGUARDANDO);
        return os;
    }

    private LavadorAtendente lavadorDisponivel(Long id) {
        LavadorAtendente lavador = new LavadorAtendente();
        lavador.setId(id);
        lavador.setAtivo(true);
        lavador.setStatus(StatusFuncionario.DISPONIVEL);
        return lavador;
    }
}
