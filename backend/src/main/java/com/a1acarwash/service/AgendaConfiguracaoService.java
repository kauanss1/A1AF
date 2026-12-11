package com.a1acarwash.service;

import com.a1acarwash.domain.ExcecaoAgenda;
import com.a1acarwash.domain.HorarioFuncionamento;
import com.a1acarwash.dto.ExcecaoAgendaRequest;
import com.a1acarwash.dto.ExcecaoAgendaResponse;
import com.a1acarwash.dto.HorarioFuncionamentoRequest;
import com.a1acarwash.dto.HorarioFuncionamentoResponse;
import com.a1acarwash.repository.ExcecaoAgendaRepository;
import com.a1acarwash.repository.HorarioFuncionamentoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AgendaConfiguracaoService {

    private final HorarioFuncionamentoRepository horarioRepository;
    private final ExcecaoAgendaRepository excecaoRepository;

    public AgendaConfiguracaoService(
            HorarioFuncionamentoRepository horarioRepository,
            ExcecaoAgendaRepository excecaoRepository
    ) {
        this.horarioRepository = horarioRepository;
        this.excecaoRepository = excecaoRepository;
    }

    @Transactional(readOnly = true)
    public List<HorarioFuncionamentoResponse> listarHorarios() {
        Map<DayOfWeek, HorarioFuncionamento> horarios = new EnumMap<>(DayOfWeek.class);
        horarioRepository.findAll().forEach(horario -> horarios.put(horario.getDiaSemana(), horario));
        return List.of(DayOfWeek.values()).stream()
                .map(dia -> map(requireHorario(horarios, dia)))
                .toList();
    }

    @Transactional
    public List<HorarioFuncionamentoResponse> atualizarHorarios(List<HorarioFuncionamentoRequest> requests) {
        if (requests == null || requests.size() != DayOfWeek.values().length
                || requests.stream().map(HorarioFuncionamentoRequest::diaSemana).distinct().count()
                != DayOfWeek.values().length) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe exatamente um horario para cada dia da semana."
            );
        }

        List<HorarioFuncionamento> horarios = requests.stream().map(request -> {
            validarHorario(request.aberto(), request.horaAbertura(), request.horaFechamento());
            HorarioFuncionamento horario = horarioRepository.findById(request.diaSemana())
                    .orElseGet(HorarioFuncionamento::new);
            horario.setDiaSemana(request.diaSemana());
            horario.setAberto(request.aberto());
            horario.setHoraAbertura(request.aberto() ? request.horaAbertura() : null);
            horario.setHoraFechamento(request.aberto() ? request.horaFechamento() : null);
            return horario;
        }).toList();
        horarioRepository.saveAll(horarios);
        return listarHorarios();
    }

    @Transactional(readOnly = true)
    public List<ExcecaoAgendaResponse> listarExcecoes() {
        return excecaoRepository.findAll().stream()
                .sorted(java.util.Comparator.comparing(ExcecaoAgenda::getData))
                .map(this::map)
                .toList();
    }

    @Transactional
    public ExcecaoAgendaResponse criarExcecao(ExcecaoAgendaRequest request) {
        if (request.data().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data nao pode estar no passado.");
        }
        if (excecaoRepository.findByData(request.data()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ja existe uma excecao cadastrada para essa data.");
        }
        if (!request.fechado()) {
            validarHorario(true, request.horaAbertura(), request.horaFechamento());
        }
        ExcecaoAgenda excecao = new ExcecaoAgenda();
        excecao.setData(request.data());
        excecao.setDescricao(request.descricao().trim());
        excecao.setFechado(request.fechado());
        excecao.setHoraAbertura(request.fechado() ? null : request.horaAbertura());
        excecao.setHoraFechamento(request.fechado() ? null : request.horaFechamento());
        return map(excecaoRepository.save(excecao));
    }

    @Transactional
    public void removerExcecao(Long id) {
        ExcecaoAgenda excecao = excecaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Excecao de agenda nao encontrada."));
        excecaoRepository.delete(excecao);
    }

    @Transactional(readOnly = true)
    public Map<LocalDate, FuncionamentoDia> funcionamentoPorData(LocalDate inicio, LocalDate fim) {
        Map<DayOfWeek, HorarioFuncionamento> semana = new EnumMap<>(DayOfWeek.class);
        horarioRepository.findAll().forEach(horario -> semana.put(horario.getDiaSemana(), horario));
        Map<LocalDate, ExcecaoAgenda> excecoes = new LinkedHashMap<>();
        excecaoRepository.findByDataBetweenOrderByDataAsc(inicio, fim)
                .forEach(excecao -> excecoes.put(excecao.getData(), excecao));

        Map<LocalDate, FuncionamentoDia> resultado = new LinkedHashMap<>();
        for (LocalDate data = inicio; !data.isAfter(fim); data = data.plusDays(1)) {
            ExcecaoAgenda excecao = excecoes.get(data);
            if (excecao != null) {
                resultado.put(data, excecao.isFechado()
                        ? new FuncionamentoDia(false, null, null, excecao.getDescricao())
                        : new FuncionamentoDia(true, excecao.getHoraAbertura(), excecao.getHoraFechamento(), null));
                continue;
            }
            HorarioFuncionamento horario = requireHorario(semana, data.getDayOfWeek());
            resultado.put(data, horario.isAberto()
                    ? new FuncionamentoDia(true, horario.getHoraAbertura(), horario.getHoraFechamento(), null)
                    : new FuncionamentoDia(false, null, null, "Unidade fechada neste dia."));
        }
        return resultado;
    }

    private HorarioFuncionamento requireHorario(Map<DayOfWeek, HorarioFuncionamento> horarios, DayOfWeek dia) {
        HorarioFuncionamento horario = horarios.get(dia);
        if (horario == null) {
            throw new IllegalStateException("Horario de funcionamento nao configurado para " + dia + ".");
        }
        return horario;
    }

    private void validarHorario(boolean aberto, LocalTime inicio, LocalTime fim) {
        if (aberto && (inicio == null || fim == null || !fim.isAfter(inicio))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O horario de fechamento deve ser posterior ao horario de abertura."
            );
        }
    }

    private HorarioFuncionamentoResponse map(HorarioFuncionamento horario) {
        return new HorarioFuncionamentoResponse(
                horario.getDiaSemana(),
                horario.isAberto(),
                horario.getHoraAbertura(),
                horario.getHoraFechamento()
        );
    }

    private ExcecaoAgendaResponse map(ExcecaoAgenda excecao) {
        return new ExcecaoAgendaResponse(
                excecao.getId(),
                excecao.getData(),
                excecao.getDescricao(),
                excecao.isFechado(),
                excecao.getHoraAbertura(),
                excecao.getHoraFechamento()
        );
    }

    public record FuncionamentoDia(
            boolean aberto,
            LocalTime horaAbertura,
            LocalTime horaFechamento,
            String motivoFechado
    ) {
    }
}
