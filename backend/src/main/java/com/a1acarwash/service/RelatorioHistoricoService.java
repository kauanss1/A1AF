package com.a1acarwash.service;

import com.a1acarwash.domain.OrdemServico;
import com.a1acarwash.domain.StatusOS;
import com.a1acarwash.domain.StatusPagamento;
import com.a1acarwash.dto.DesempenhoLavadorResponse;
import com.a1acarwash.dto.FaturamentoResponse;
import com.a1acarwash.dto.HistoricoResponse;
import com.a1acarwash.dto.ServicoRealizadoResponse;
import com.a1acarwash.repository.LavadorAtendenteRepository;
import com.a1acarwash.repository.OrdemServicoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RelatorioHistoricoService {

    private final OrdemServicoRepository ordemServicoRepository;
    private final LavadorAtendenteRepository lavadorRepository;

    public RelatorioHistoricoService(
            OrdemServicoRepository ordemServicoRepository,
            LavadorAtendenteRepository lavadorRepository
    ) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.lavadorRepository = lavadorRepository;
    }

    @Transactional(readOnly = true)
    public FaturamentoResponse faturamento(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null) {
            inicio = LocalDateTime.now().withDayOfMonth(1).withHour(0)
                    .withMinute(0).withSecond(0).withNano(0);
        }
        if (fim == null) {
            fim = LocalDateTime.now();
        }
        if (fim.isBefore(inicio)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Periodo final anterior ao periodo inicial."
            );
        }
        List<OrdemServico> ordens = ordemServicoRepository
                .findByStatusAndDataHoraBetween(StatusOS.FINALIZADO, inicio, fim)
                .stream()
                .filter(os -> os.getPagamento() != null
                        && os.getPagamento().getStatus() == StatusPagamento.APROVADO)
                .toList();
        BigDecimal faturamento = ordens.stream()
                .map(OrdemServico::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new FaturamentoResponse(inicio, fim, faturamento, ordens.size());
    }

    @Transactional(readOnly = true)
    public List<ServicoRealizadoResponse> servicosRealizados(
            LocalDateTime inicio,
            LocalDateTime fim
    ) {
        if (fim == null) {
            fim = LocalDateTime.now();
        }
        List<OrdemServico> ordens = inicio == null
                ? ordemServicoRepository.findByStatusAndDataHoraLessThanEqual(StatusOS.FINALIZADO, fim)
                : ordemServicoRepository.findByStatusAndDataHoraBetween(StatusOS.FINALIZADO, inicio, fim);

        Map<Long, ServicoRealizadoResponse> acumulado = new LinkedHashMap<>();
        for (OrdemServico os : ordens) {
            for (var item : os.getItensServico()) {
                Long tipoId = item.getTipoServico().getId();
                var atual = acumulado.get(tipoId);
                long quantidade = item.getQuantidade();
                BigDecimal faturamento = item.calcularSubtotal();
                if (atual == null) {
                    acumulado.put(tipoId, new ServicoRealizadoResponse(
                            tipoId,
                            item.getTipoServico().getDescricao(),
                            quantidade,
                            faturamento
                    ));
                } else {
                    acumulado.put(tipoId, new ServicoRealizadoResponse(
                            tipoId,
                            atual.descricao(),
                            atual.quantidade() + quantidade,
                            atual.faturamento().add(faturamento)
                    ));
                }
            }
        }
        return new ArrayList<>(acumulado.values());
    }

    @Transactional(readOnly = true)
    public List<DesempenhoLavadorResponse> desempenhoLavadores() {
        List<OrdemServico> ordens = ordemServicoRepository.findByStatus(StatusOS.FINALIZADO);
        Map<Long, DesempenhoLavadorResponse> acumulado = new LinkedHashMap<>();
        for (OrdemServico os : ordens) {
            if (os.getLavadorAtendente() == null
                    || os.getPagamento() == null
                    || os.getPagamento().getStatus() != StatusPagamento.APROVADO) {
                continue;
            }
            Long lavadorId = os.getLavadorAtendente().getId();
            var atual = acumulado.get(lavadorId);
            if (atual == null) {
                acumulado.put(lavadorId, new DesempenhoLavadorResponse(
                        lavadorId,
                        os.getLavadorAtendente().getNome(),
                        1,
                        os.getValorTotal()
                ));
            } else {
                acumulado.put(lavadorId, new DesempenhoLavadorResponse(
                        lavadorId,
                        atual.nome(),
                        atual.ordensFinalizadas() + 1,
                        atual.faturamentoGerado().add(os.getValorTotal())
                ));
            }
        }
        return new ArrayList<>(acumulado.values());
    }

    @Transactional(readOnly = true)
    public List<HistoricoResponse> historicoCliente(Long clienteId) {
        if (!ordemServicoRepository.findByClienteId(clienteId).isEmpty()) {
            return ordemServicoRepository.findByClienteId(clienteId).stream()
                    .map(this::mapHistorico).toList();
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Historico nao encontrado.");
    }

    @Transactional(readOnly = true)
    public List<HistoricoResponse> historicoVeiculo(Long veiculoId) {
        List<OrdemServico> ordens = ordemServicoRepository.findByVeiculoId(veiculoId);
        if (ordens.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Historico nao encontrado.");
        }
        return ordens.stream().map(this::mapHistorico).toList();
    }

    private HistoricoResponse mapHistorico(OrdemServico os) {
        return new HistoricoResponse(
                os.getId(),
                os.getDataHora(),
                os.getStatus(),
                os.getValorTotal(),
                os.getCliente().getNome(),
                os.getVeiculo().getPlaca()
        );
    }
}
