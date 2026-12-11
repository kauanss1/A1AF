package com.a1acarwash.service;

import com.a1acarwash.domain.Agendamento;
import com.a1acarwash.domain.AgendamentoItemServico;
import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.ItemServico;
import com.a1acarwash.domain.LavadorAtendente;
import com.a1acarwash.domain.OrdemServico;
import com.a1acarwash.domain.StatusAgendamento;
import com.a1acarwash.domain.StatusFuncionario;
import com.a1acarwash.domain.StatusOS;
import com.a1acarwash.domain.TipoServico;
import com.a1acarwash.domain.Veiculo;
import com.a1acarwash.dto.AgendamentoRequest;
import com.a1acarwash.dto.SolicitarAgendamentoRequest;
import com.a1acarwash.repository.AgendamentoRepository;
import com.a1acarwash.repository.ClienteRepository;
import com.a1acarwash.repository.LavadorAtendenteRepository;
import com.a1acarwash.repository.OrdemServicoRepository;
import com.a1acarwash.repository.TipoServicoRepository;
import com.a1acarwash.repository.VeiculoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AgendamentoServiceTest {

    private AgendamentoRepository agendamentoRepository;
    private OrdemServicoRepository ordemServicoRepository;
    private LavadorAtendenteRepository lavadorRepository;
    private ClienteRepository clienteRepository;
    private VeiculoRepository veiculoRepository;
    private TipoServicoRepository tipoServicoRepository;
    private AgendaConfiguracaoService agendaConfiguracaoService;
    private AgendamentoService service;

    @BeforeEach
    void setUp() {
        agendamentoRepository = mock(AgendamentoRepository.class);
        ordemServicoRepository = mock(OrdemServicoRepository.class);
        lavadorRepository = mock(LavadorAtendenteRepository.class);
        clienteRepository = mock(ClienteRepository.class);
        veiculoRepository = mock(VeiculoRepository.class);
        tipoServicoRepository = mock(TipoServicoRepository.class);
        agendaConfiguracaoService = mock(AgendaConfiguracaoService.class);
        service = new AgendamentoService(
                agendamentoRepository,
                ordemServicoRepository,
                lavadorRepository,
                clienteRepository,
                veiculoRepository,
                tipoServicoRepository,
                agendaConfiguracaoService
        );
        when(agendaConfiguracaoService.funcionamentoPorData(any(LocalDate.class), any(LocalDate.class)))
                .thenAnswer(invocation -> {
                    LocalDate dia = invocation.getArgument(0);
                    return java.util.Map.of(
                            dia,
                            new AgendaConfiguracaoService.FuncionamentoDia(
                                    true,
                                    java.time.LocalTime.of(8, 0),
                                    java.time.LocalTime.of(18, 0),
                                    null
                            )
                    );
                });
    }

    @Test
    void solicitacaoDoClientePermanecePendenteSemCriarOS() {
        Cliente cliente = new Cliente();
        cliente.setId(101L);
        cliente.setNome("Marcos Oliveira");
        Veiculo veiculo = new Veiculo();
        veiculo.setId(301L);
        veiculo.setPlaca("ABC-1D23");
        veiculo.setModelo("Onix");
        TipoServico servico = servico();
        LavadorAtendente lavador = lavadorDisponivel();

        when(clienteRepository.findById(101L)).thenReturn(Optional.of(cliente));
        when(veiculoRepository.findByIdAndClienteId(301L, 101L)).thenReturn(Optional.of(veiculo));
        when(tipoServicoRepository.findById(10L)).thenReturn(Optional.of(servico));
        when(lavadorRepository.findAll()).thenReturn(List.of(lavador));
        when(agendamentoRepository.findByDataHoraGreaterThanEqualAndDataHoraLessThan(
                any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(List.of());
        when(agendamentoRepository.save(any(Agendamento.class))).thenAnswer(invocation -> {
            Agendamento salvo = invocation.getArgument(0);
            salvo.setId(700L);
            return salvo;
        });
        var response = service.solicitar(
                101L,
                new SolicitarAgendamentoRequest(301L, List.of(10L), proximoDiaUtil().atTime(10, 0), false)
        );

        assertEquals(StatusAgendamento.AGENDADO, response.status());
        assertNull(response.ordemServicoId());
        assertEquals(List.of("Lavagem simples"), response.servicos());
        verify(ordemServicoRepository, never()).save(any(OrdemServico.class));
    }

    @Test
    void aprovacaoCriaOrdemComOsItensEPrecosSolicitados() {
        Agendamento agendamento = agendamentoPendente();
        when(agendamentoRepository.findById(700L)).thenReturn(Optional.of(agendamento));
        when(ordemServicoRepository.findByAgendamentoId(700L)).thenReturn(Optional.empty());
        when(ordemServicoRepository.save(any(OrdemServico.class))).thenAnswer(invocation -> {
            OrdemServico salva = invocation.getArgument(0);
            salva.setId(900L);
            return salva;
        });

        var response = service.confirmar(700L);

        assertEquals(StatusAgendamento.CONFIRMADO, response.status());
        assertEquals(900L, response.ordemServicoId());
        var captor = org.mockito.ArgumentCaptor.forClass(OrdemServico.class);
        verify(ordemServicoRepository).save(captor.capture());
        OrdemServico ordem = captor.getValue();
        assertEquals(StatusOS.AGUARDANDO, ordem.getStatus());
        assertEquals(new BigDecimal("29.90"), ordem.getValorTotal());
        assertEquals(1, ordem.getItensServico().size());
        assertEquals(new BigDecimal("29.90"), ordem.getItensServico().get(0).getPrecoUnitario());
    }

    @Test
    void aprovacaoRepetidaNaoCriaUmaSegundaOrdem() {
        Agendamento agendamento = agendamentoPendente();
        OrdemServico ordemExistente = new OrdemServico();
        ordemExistente.setId(900L);
        ordemExistente.setCliente(agendamento.getCliente());
        ordemExistente.setVeiculo(agendamento.getVeiculo());
        agendamento.setStatus(StatusAgendamento.CONFIRMADO);
        when(agendamentoRepository.findById(700L)).thenReturn(Optional.of(agendamento));
        when(ordemServicoRepository.findByAgendamentoId(700L)).thenReturn(Optional.of(ordemExistente));

        var response = service.confirmar(700L);

        assertEquals(900L, response.ordemServicoId());
        verify(ordemServicoRepository, never()).save(any(OrdemServico.class));
    }

    @Test
    void naoAprovaAgendamentoCancelado() {
        Agendamento agendamento = agendamentoPendente();
        agendamento.cancelar();
        when(agendamentoRepository.findById(700L)).thenReturn(Optional.of(agendamento));

        var exception = assertThrows(ResponseStatusException.class, () -> service.confirmar(700L));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(ordemServicoRepository, never()).save(any(OrdemServico.class));
    }

    @Test
    void ofereceHorariosLivresMesmoQuandoDataJaTemOutroAgendamento() {
        LocalDate data = proximoDiaUtil();
        Agendamento reserva = new Agendamento();
        reserva.setDataHora(data.atTime(10, 0));
        reserva.setStatus(StatusAgendamento.AGENDADO);
        AgendamentoItemServico item = new AgendamentoItemServico();
        item.setTipoServico(servico());
        item.setQuantidade(1);
        reserva.addItemServico(item);
        when(tipoServicoRepository.findById(10L)).thenReturn(Optional.of(servico()));
        when(lavadorRepository.findAll()).thenReturn(List.of(lavadorDisponivel()));
        when(agendamentoRepository.findByDataHoraGreaterThanEqualAndDataHoraLessThan(
                any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(List.of(reserva));

        List<LocalDateTime> horarios = service.horariosDisponiveis(data, List.of(10L), false);

        assertTrue(horarios.contains(data.atTime(8, 0)));
        assertFalse(horarios.contains(data.atTime(10, 0)));
        assertFalse(horarios.contains(data.atTime(10, 30)));
        assertTrue(horarios.contains(data.atTime(11, 0)));
    }

    @Test
    void naoOfereceHorariosEmDiaFechadoPelaConfiguracao() {
        LocalDate data = proximoDiaUtil();
        when(agendaConfiguracaoService.funcionamentoPorData(data, data)).thenReturn(
                java.util.Map.of(data, new AgendaConfiguracaoService.FuncionamentoDia(false, null, null, "Feriado"))
        );
        when(tipoServicoRepository.findById(10L)).thenReturn(Optional.of(servico()));

        assertTrue(service.horariosDisponiveis(data, List.of(10L), false).isEmpty());
        verify(agendamentoRepository, never()).findByDataHoraGreaterThanEqualAndDataHoraLessThan(
                any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void calendarioMantemDiaDisponivelQuandoAindaHaHorariosLivres() {
        YearMonth mes = YearMonth.now().plusMonths(1);
        LocalDate dataReservada = mes.atDay(10);
        Agendamento reserva = new Agendamento();
        reserva.setDataHora(dataReservada.atTime(10, 0));
        reserva.setStatus(StatusAgendamento.AGENDADO);
        when(agendaConfiguracaoService.funcionamentoPorData(mes.atDay(1), mes.atEndOfMonth()))
                .thenReturn(java.util.Map.of(
                        dataReservada,
                        new AgendaConfiguracaoService.FuncionamentoDia(
                                true,
                                java.time.LocalTime.of(8, 0),
                                java.time.LocalTime.of(18, 0),
                                null
                        )
                ));
        when(lavadorRepository.findAll()).thenReturn(List.of(lavadorDisponivel()));

        var dia = service.calendario(mes).stream()
                .filter(item -> item.data().equals(dataReservada))
                .findFirst()
                .orElseThrow();

        assertTrue(dia.disponivel());
        assertNull(dia.motivo());
    }

    @Test
    void agendamentoCanceladoLiberaOsHorariosDaData() {
        LocalDate data = proximoDiaUtil();
        Agendamento cancelado = new Agendamento();
        cancelado.setDataHora(data.atTime(10, 0));
        cancelado.setStatus(StatusAgendamento.CANCELADO);
        when(tipoServicoRepository.findById(10L)).thenReturn(Optional.of(servico()));
        when(lavadorRepository.findAll()).thenReturn(List.of(lavadorDisponivel()));
        when(agendamentoRepository.findByDataHoraGreaterThanEqualAndDataHoraLessThan(
                any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(List.of(cancelado));

        assertFalse(service.horariosDisponiveis(data, List.of(10L), false).isEmpty());
    }

    @Test
    void reagendamentoDaEquipeTambemRespeitaDataReservada() {
        LocalDate data = proximoDiaUtil();
        OrdemServico ordem = new OrdemServico();
        ordem.setId(900L);
        ItemServico item = new ItemServico();
        item.setTipoServico(servico());
        item.setQuantidade(1);
        ordem.addItemServico(item);
        Agendamento reserva = new Agendamento();
        reserva.setId(701L);
        reserva.setDataHora(data.atTime(10, 0));
        reserva.setStatus(StatusAgendamento.AGENDADO);
        AgendamentoItemServico itemAgendado = new AgendamentoItemServico();
        itemAgendado.setTipoServico(servico());
        itemAgendado.setQuantidade(1);
        reserva.addItemServico(itemAgendado);
        when(ordemServicoRepository.findById(900L)).thenReturn(Optional.of(ordem));
        when(lavadorRepository.findAll()).thenReturn(List.of(lavadorDisponivel()));
        when(agendamentoRepository.findByDataHoraGreaterThanEqualAndDataHoraLessThan(
                any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(List.of(reserva));

        var exception = assertThrows(
                ResponseStatusException.class,
                () -> service.agendar(new AgendamentoRequest(900L, data.atTime(10, 30), null))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(agendamentoRepository, never()).save(any(Agendamento.class));
    }

    private Agendamento agendamentoPendente() {
        Agendamento agendamento = new Agendamento();
        agendamento.setId(700L);
        agendamento.setDataHora(proximoDiaUtil().atTime(10, 0));
        agendamento.setStatus(StatusAgendamento.AGENDADO);
        Cliente cliente = new Cliente();
        cliente.setId(101L);
        cliente.setNome("Marcos Oliveira");
        agendamento.setCliente(cliente);
        Veiculo veiculo = new Veiculo();
        veiculo.setId(301L);
        veiculo.setPlaca("ABC-1D23");
        veiculo.setModelo("Onix");
        agendamento.setVeiculo(veiculo);
        AgendamentoItemServico item = new AgendamentoItemServico();
        item.setTipoServico(servico());
        item.setQuantidade(1);
        item.setPrecoUnitario(new BigDecimal("29.90"));
        agendamento.addItemServico(item);
        return agendamento;
    }

    private TipoServico servico() {
        TipoServico servico = new TipoServico();
        servico.setId(10L);
        servico.setDescricao("Lavagem simples");
        servico.setPrecoBase(new BigDecimal("29.90"));
        servico.setDuracaoMin(45);
        servico.setAtivo(true);
        return servico;
    }

    private LavadorAtendente lavadorDisponivel() {
        LavadorAtendente lavador = new LavadorAtendente();
        lavador.setAtivo(true);
        lavador.setStatus(StatusFuncionario.DISPONIVEL);
        return lavador;
    }

    private LocalDate proximoDiaUtil() {
        LocalDate data = LocalDate.now().plusDays(1);
        while (data.getDayOfWeek().getValue() == 7) {
            data = data.plusDays(1);
        }
        return data;
    }

}
