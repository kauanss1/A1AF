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
import com.a1acarwash.dto.AgendamentoResponse;
import com.a1acarwash.dto.CalendarioDiaResponse;
import com.a1acarwash.dto.SolicitarAgendamentoRequest;
import com.a1acarwash.repository.AgendamentoRepository;
import com.a1acarwash.repository.ClienteRepository;
import com.a1acarwash.repository.LavadorAtendenteRepository;
import com.a1acarwash.repository.OrdemServicoRepository;
import com.a1acarwash.repository.TipoServicoRepository;
import com.a1acarwash.repository.VeiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@Service
public class AgendamentoService {

    private static final int INTERVALO_HORARIOS_MINUTOS = 30;

    private final AgendamentoRepository agendamentoRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final LavadorAtendenteRepository lavadorRepository;
    private final ClienteRepository clienteRepository;
    private final VeiculoRepository veiculoRepository;
    private final TipoServicoRepository tipoServicoRepository;
    private final AgendaConfiguracaoService agendaConfiguracaoService;

    public AgendamentoService(
            AgendamentoRepository agendamentoRepository,
            OrdemServicoRepository ordemServicoRepository,
            LavadorAtendenteRepository lavadorRepository,
            ClienteRepository clienteRepository,
            VeiculoRepository veiculoRepository,
            TipoServicoRepository tipoServicoRepository,
            AgendaConfiguracaoService agendaConfiguracaoService
    ) {
        this.agendamentoRepository = agendamentoRepository;
        this.ordemServicoRepository = ordemServicoRepository;
        this.lavadorRepository = lavadorRepository;
        this.clienteRepository = clienteRepository;
        this.veiculoRepository = veiculoRepository;
        this.tipoServicoRepository = tipoServicoRepository;
        this.agendaConfiguracaoService = agendaConfiguracaoService;
    }

    @Transactional
    public AgendamentoResponse solicitar(Long clienteId, SolicitarAgendamentoRequest request) {
        List<TipoServico> servicos = carregarServicosAtivos(request.servicoIds());
        int duracaoMinutos = calcularDuracao(servicos);
        validarHorarioSolicitado(request.dataHora(), duracaoMinutos, null, request.modoDemo());

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente nao encontrado."));
        Veiculo veiculo = veiculoRepository.findByIdAndClienteId(request.veiculoId(), clienteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Veiculo nao encontrado para este cliente."
                ));

        Agendamento agendamento = new Agendamento();
        agendamento.setCliente(cliente);
        agendamento.setVeiculo(veiculo);
        agendamento.setDataHora(request.dataHora());
        agendamento.setStatus(StatusAgendamento.AGENDADO);
        for (TipoServico servico : servicos) {
            AgendamentoItemServico item = new AgendamentoItemServico();
            item.setTipoServico(servico);
            item.setQuantidade(1);
            item.setPrecoUnitario(servico.getPrecoBase());
            agendamento.addItemServico(item);
        }
        agendamento = agendamentoRepository.save(agendamento);
        return map(agendamento, null);
    }

    @Transactional(readOnly = true)
    public List<LocalDateTime> horariosDisponiveis(LocalDate data, List<Long> servicoIds, boolean modoDemo) {
        if (data == null
                || data.isBefore(LocalDate.now())
                || servicoIds == null
                || servicoIds.isEmpty()) {
            return List.of();
        }
        int duracaoMinutos = calcularDuracao(carregarServicosAtivos(servicoIds));
        AgendaConfiguracaoService.FuncionamentoDia funcionamento =
                agendaConfiguracaoService.funcionamentoPorData(data, data).get(data);
        if (funcionamento == null || !funcionamento.aberto() || contarLavadoresAgendaveis() == 0) {
            return List.of();
        }

        LocalDateTime inicioDia = data.atStartOfDay();
        List<Agendamento> doDia = agendamentoRepository.findByDataHoraGreaterThanEqualAndDataHoraLessThan(
                inicioDia,
                data.plusDays(1).atStartOfDay()
        );
        LocalDateTime primeiroHorario = data.atTime(funcionamento.horaAbertura());
        if (data.equals(LocalDate.now())) {
            LocalDateTime limite = LocalDateTime.now().plusHours(modoDemo ? 0 : 1);
            LocalDateTime antecedenciaMinima = limite.withSecond(0).withNano(0);
            if (antecedenciaMinima.isBefore(limite)) {
                antecedenciaMinima = antecedenciaMinima.plusMinutes(1);
            }
            int minutosAjuste = antecedenciaMinima.getMinute() % INTERVALO_HORARIOS_MINUTOS;
            if (minutosAjuste != 0) {
                antecedenciaMinima = antecedenciaMinima.plusMinutes(INTERVALO_HORARIOS_MINUTOS - minutosAjuste);
            }
            if (antecedenciaMinima.isAfter(primeiroHorario)) {
                primeiroHorario = antecedenciaMinima;
            }
        }

        LocalDateTime ultimoInicio = data.atTime(funcionamento.horaFechamento()).minusMinutes(duracaoMinutos);
        List<LocalDateTime> horarios = new java.util.ArrayList<>();
        for (LocalDateTime inicio = primeiroHorario;
             !inicio.isAfter(ultimoInicio);
             inicio = inicio.plusMinutes(INTERVALO_HORARIOS_MINUTOS)) {
            LocalDateTime fim = inicio.plusMinutes(duracaoMinutos);
            boolean conflita = false;
            for (Agendamento agendamento : doDia) {
                if (agendamento.getStatus() == StatusAgendamento.CANCELADO) {
                    continue;
                }
                int duracaoExistente = agendamento.getItensServico().stream()
                        .mapToInt(item -> item.getTipoServico().getDuracaoMin() * item.getQuantidade())
                        .sum();
                LocalDateTime fimExistente = agendamento.getDataHora().plusMinutes(duracaoExistente);
                if (inicio.isBefore(fimExistente) && fim.isAfter(agendamento.getDataHora())) {
                    conflita = true;
                    break;
                }
            }
            if (!conflita) {
                horarios.add(inicio);
            }
        }
        return horarios;
    }

    @Transactional(readOnly = true)
    public List<CalendarioDiaResponse> calendario(YearMonth mes) {
        LocalDate inicio = mes.atDay(1);
        LocalDate fim = mes.atEndOfMonth();
        Map<LocalDate, AgendaConfiguracaoService.FuncionamentoDia> funcionamento =
                agendaConfiguracaoService.funcionamentoPorData(inicio, fim);
        boolean haLavadores = contarLavadoresAgendaveis() > 0;

        return inicio.datesUntil(fim.plusDays(1))
                .map(data -> {
                    if (data.isBefore(LocalDate.now())) {
                        return new CalendarioDiaResponse(data, false, "Data passada.");
                    }
                    AgendaConfiguracaoService.FuncionamentoDia dia = funcionamento.get(data);
                    if (dia == null || !dia.aberto()) {
                        return new CalendarioDiaResponse(
                                data,
                                false,
                                dia == null ? "Funcionamento nao configurado." : dia.motivoFechado()
                        );
                    }
                    if (!haLavadores) {
                        return new CalendarioDiaResponse(data, false, "Nao ha lavadores disponiveis.");
                    }
                    return new CalendarioDiaResponse(data, true, null);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResponse> listarParaEquipe() {
        return agendamentoRepository.findAllByOrderByDataHoraAsc().stream()
                .map(this::map)
                .toList();
    }

    @Transactional
    public AgendamentoResponse agendar(AgendamentoRequest request) {
        OrdemServico os = ordemServicoRepository.findById(request.ordemServicoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordem de servico nao encontrada."));
        int duracaoMinutos = os.getItensServico().stream()
                .mapToInt(item -> item.getTipoServico().getDuracaoMin() * item.getQuantidade())
                .sum();
        if (duracaoMinutos <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A ordem precisa ter servicos para agendamento.");
        }
        Long agendamentoAtualId = os.getAgendamento() == null ? null : os.getAgendamento().getId();
        validarHorarioSolicitado(request.dataHora(), duracaoMinutos, agendamentoAtualId, false);

        LavadorAtendente lavador = null;
        if (request.lavadorAtendenteId() != null) {
            lavador = lavadorRepository.findById(request.lavadorAtendenteId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lavador nao encontrado."));
            if (lavador.getStatus() != StatusFuncionario.DISPONIVEL || !lavador.isAtivo()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Lavador nao esta disponivel no horario.");
            }
        }

        if (os.getAgendamento() != null) {
            os.getAgendamento().cancelar();
        }
        Agendamento novo = new Agendamento();
        novo.setDataHora(request.dataHora());
        novo.setStatus(StatusAgendamento.AGENDADO);
        novo.setCliente(os.getCliente());
        novo.setVeiculo(os.getVeiculo());
        novo.setLavadorAtendente(lavador);
        for (ItemServico item : os.getItensServico()) {
            AgendamentoItemServico snapshot = new AgendamentoItemServico();
            snapshot.setTipoServico(item.getTipoServico());
            snapshot.setQuantidade(item.getQuantidade());
            snapshot.setPrecoUnitario(item.getPrecoUnitario());
            novo.addItemServico(snapshot);
        }
        novo = agendamentoRepository.save(novo);
        os.setAgendamento(novo);
        return map(novo, os);
    }

    @Transactional
    public AgendamentoResponse confirmar(Long id) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento nao encontrado."));
        if (agendamento.getStatus() == StatusAgendamento.CANCELADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Agendamento cancelado nao pode ser aprovado.");
        }
        OrdemServico ordemExistente = ordemServicoRepository.findByAgendamentoId(id).orElse(null);
        if (ordemExistente != null) {
            if (agendamento.getStatus() == StatusAgendamento.AGENDADO) {
                agendamento.confirmar();
            }
            return map(agendamento, ordemExistente);
        }
        if (agendamento.getStatus() != StatusAgendamento.AGENDADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente solicitacoes pendentes podem ser aprovadas.");
        }
        if (agendamento.getCliente() == null
                || agendamento.getVeiculo() == null
                || agendamento.getItensServico().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este agendamento nao possui os dados necessarios para gerar uma ordem de servico."
            );
        }

        agendamento.confirmar();
        OrdemServico ordem = new OrdemServico();
        ordem.setCliente(agendamento.getCliente());
        ordem.setVeiculo(agendamento.getVeiculo());
        ordem.setDataHora(LocalDateTime.now());
        ordem.setStatus(StatusOS.AGUARDANDO);
        ordem.setAgendamento(agendamento);
        agendamento.getItensServico().forEach(itemAgendado -> {
            ItemServico item = new ItemServico();
            item.setTipoServico(itemAgendado.getTipoServico());
            item.setQuantidade(itemAgendado.getQuantidade());
            item.setPrecoUnitario(itemAgendado.getPrecoUnitario());
            ordem.addItemServico(item);
        });
        ordem.calcularValorTotal();
        return map(agendamento, ordemServicoRepository.save(ordem));
    }

    @Transactional
    public void cancelar(Long id) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento nao encontrado."));
        if (agendamento.getDataHora().isBefore(LocalDateTime.now().plusHours(1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cancelamento exige ao menos 1 hora de antecedencia.");
        }
        OrdemServico ordem = ordemServicoRepository.findByAgendamentoId(id).orElse(null);
        if (ordem != null) {
            if (ordem.getStatus() != StatusOS.AGUARDANDO) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "O servico ja foi iniciado e nao pode ser cancelado pelo cliente.");
            }
            ordem.cancelar();
            if (ordem.getLavadorAtendente() != null) {
                ordem.getLavadorAtendente().setStatus(StatusFuncionario.DISPONIVEL);
            }
        }
        agendamento.cancelar();
    }

    @Transactional(readOnly = true)
    public Long buscarClienteId(Long agendamentoId) {
        Agendamento agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento nao encontrado."));
        if (agendamento.getCliente() != null) {
            return agendamento.getCliente().getId();
        }
        return ordemServicoRepository.findByAgendamentoId(agendamentoId)
                .map(os -> os.getCliente().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cliente do agendamento nao encontrado."));
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResponse> consultarPorCliente(Long clienteId) {
        return agendamentoRepository.findByClienteIdOrderByDataHoraDesc(clienteId).stream()
                .map(this::map)
                .toList();
    }

    private List<TipoServico> carregarServicosAtivos(List<Long> servicoIds) {
        if (servicoIds == null || servicoIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione ao menos um servico.");
        }
        return servicoIds.stream().distinct().map(id -> {
            TipoServico servico = tipoServicoRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de servico nao encontrado."));
            if (!servico.isAtivo()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O servico selecionado esta inativo.");
            }
            return servico;
        }).toList();
    }

    private void validarHorarioSolicitado(
            LocalDateTime dataHora,
            int duracaoMinutos,
            Long agendamentoIgnoradoId,
            boolean modoDemo
    ) {
        validarAntecedencia(dataHora, modoDemo);
        AgendaConfiguracaoService.FuncionamentoDia funcionamento =
                agendaConfiguracaoService.funcionamentoPorData(dataHora.toLocalDate(), dataHora.toLocalDate())
                        .get(dataHora.toLocalDate());
        if (funcionamento == null
                || !funcionamento.aberto()
                || dataHora.toLocalTime().isBefore(funcionamento.horaAbertura())
                || dataHora.toLocalTime().plusMinutes(duracaoMinutos).isAfter(funcionamento.horaFechamento())
                || dataHora.getMinute() % INTERVALO_HORARIOS_MINUTOS != 0
                || dataHora.getSecond() != 0
                || dataHora.getNano() != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    funcionamento == null || !funcionamento.aberto()
                            ? "A unidade nao funciona nesta data."
                            : "Horario fora do funcionamento da unidade."
            );
        }
        if (contarLavadoresAgendaveis() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nao ha lavadores disponiveis para agendamento.");
        }
        LocalDate dia = dataHora.toLocalDate();
        List<Agendamento> doDia = agendamentoRepository.findByDataHoraGreaterThanEqualAndDataHoraLessThan(
                dia.atStartOfDay(),
                dia.plusDays(1).atStartOfDay()
        );
        for (Agendamento agendamento : doDia) {
            if (agendamento.getStatus() == StatusAgendamento.CANCELADO
                    || (agendamentoIgnoradoId != null && agendamentoIgnoradoId.equals(agendamento.getId()))) {
                continue;
            }
            int duracaoExistente = agendamento.getItensServico().stream()
                    .mapToInt(item -> item.getTipoServico().getDuracaoMin() * item.getQuantidade())
                    .sum();
            LocalDateTime fimSolicitado = dataHora.plusMinutes(duracaoMinutos);
            LocalDateTime fimExistente = agendamento.getDataHora().plusMinutes(duracaoExistente);
            if (dataHora.isBefore(fimExistente) && fimSolicitado.isAfter(agendamento.getDataHora())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Este horario conflita com outro agendamento.");
            }
        }
    }

    private long contarLavadoresAgendaveis() {
        return lavadorRepository.findAll().stream()
                .filter(LavadorAtendente::isAtivo)
                .filter(lavador -> lavador.getStatus() != StatusFuncionario.INATIVO
                        && lavador.getStatus() != StatusFuncionario.FOLGA)
                .count();
    }

    private int calcularDuracao(List<TipoServico> servicos) {
        return servicos.stream().mapToInt(TipoServico::getDuracaoMin).sum();
    }

    private void validarAntecedencia(LocalDateTime dataHora, boolean modoDemo) {
        LocalDateTime limite = LocalDateTime.now().plusHours(modoDemo ? 0 : 1);
        if (dataHora == null || dataHora.isBefore(limite)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    modoDemo
                            ? "O agendamento deve ocorrer no futuro."
                            : "Agendamento exige ao menos 1 hora de antecedencia."
            );
        }
    }

    @Transactional
    public AgendamentoResponse atendimentoPresencial(Long clienteId, Long veiculoId, List<Long> servicoIds) {
        List<TipoServico> servicos = carregarServicosAtivos(servicoIds);
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente nao encontrado."));
        Veiculo veiculo = veiculoRepository.findByIdAndClienteId(veiculoId, clienteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Veiculo nao encontrado para este cliente."
                ));

        Agendamento agendamento = new Agendamento();
        agendamento.setCliente(cliente);
        agendamento.setVeiculo(veiculo);
        agendamento.setDataHora(LocalDateTime.now().withSecond(0).withNano(0));
        agendamento.setStatus(StatusAgendamento.CONFIRMADO);
        for (TipoServico servico : servicos) {
            AgendamentoItemServico item = new AgendamentoItemServico();
            item.setTipoServico(servico);
            item.setQuantidade(1);
            item.setPrecoUnitario(servico.getPrecoBase());
            agendamento.addItemServico(item);
        }
        agendamento = agendamentoRepository.save(agendamento);

        OrdemServico ordem = new OrdemServico();
        ordem.setCliente(cliente);
        ordem.setVeiculo(veiculo);
        ordem.setDataHora(agendamento.getDataHora());
        ordem.setStatus(StatusOS.AGUARDANDO);
        ordem.setAgendamento(agendamento);
        agendamento.getItensServico().forEach(itemAgendado -> {
            ItemServico item = new ItemServico();
            item.setTipoServico(itemAgendado.getTipoServico());
            item.setQuantidade(itemAgendado.getQuantidade());
            item.setPrecoUnitario(itemAgendado.getPrecoUnitario());
            ordem.addItemServico(item);
        });
        ordem.calcularValorTotal();
        return map(agendamento, ordemServicoRepository.save(ordem));
    }

    private AgendamentoResponse map(Agendamento agendamento) {
        OrdemServico ordem = ordemServicoRepository.findByAgendamentoId(agendamento.getId()).orElse(null);
        return map(agendamento, ordem);
    }

    private AgendamentoResponse map(Agendamento agendamento, OrdemServico ordem) {
        Cliente cliente = agendamento.getCliente() != null
                ? agendamento.getCliente()
                : ordem == null ? null : ordem.getCliente();
        Veiculo veiculo = agendamento.getVeiculo() != null
                ? agendamento.getVeiculo()
                : ordem == null ? null : ordem.getVeiculo();
        List<String> servicos = !agendamento.getItensServico().isEmpty()
                ? agendamento.getItensServico().stream()
                        .map(item -> item.getTipoServico().getDescricao())
                        .toList()
                : ordem == null ? List.of()
                        : ordem.getItensServico().stream()
                                .map(item -> item.getTipoServico().getDescricao())
                                .toList();
        LavadorAtendente lavador = agendamento.getLavadorAtendente() != null
                ? agendamento.getLavadorAtendente()
                : ordem == null ? null : ordem.getLavadorAtendente();
        return new AgendamentoResponse(
                agendamento.getId(),
                agendamento.getDataHora(),
                agendamento.getStatus(),
                ordem == null ? null : ordem.getId(),
                lavador == null ? null : lavador.getId(),
                cliente == null ? null : cliente.getId(),
                cliente == null ? null : cliente.getNome(),
                veiculo == null ? null : veiculo.getId(),
                veiculo == null ? null : veiculo.getPlaca() + " · " + veiculo.getModelo(),
                servicos
        );
    }
}
