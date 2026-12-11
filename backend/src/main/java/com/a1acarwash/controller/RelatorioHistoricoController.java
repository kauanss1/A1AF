package com.a1acarwash.controller;

import com.a1acarwash.dto.DesempenhoLavadorResponse;
import com.a1acarwash.dto.FaturamentoResponse;
import com.a1acarwash.dto.HistoricoResponse;
import com.a1acarwash.dto.ServicoRealizadoResponse;
import com.a1acarwash.service.RelatorioHistoricoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping
public class RelatorioHistoricoController {

    private final RelatorioHistoricoService service;

    public RelatorioHistoricoController(RelatorioHistoricoService service) {
        this.service = service;
    }

    @GetMapping("/relatorios/faturamento")
    @PreAuthorize("hasRole('GERENTE')")
    public FaturamentoResponse faturamento(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim
    ) {
        return service.faturamento(inicio, fim);
    }

    @GetMapping("/relatorios/servicos-realizados")
    @PreAuthorize("hasRole('GERENTE')")
    public List<ServicoRealizadoResponse> servicosRealizados(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim
    ) {
        return service.servicosRealizados(inicio, fim);
    }

    @GetMapping("/relatorios/desempenho-lavadores")
    @PreAuthorize("hasRole('GERENTE')")
    public List<DesempenhoLavadorResponse> desempenhoLavadores() {
        return service.desempenhoLavadores();
    }

    @GetMapping("/historico/clientes/{clienteId}")
    @PreAuthorize("hasAnyRole('GERENTE','ATENDENTE_LAVADOR')")
    public List<HistoricoResponse> historicoCliente(@PathVariable Long clienteId) {
        return service.historicoCliente(clienteId);
    }

    @GetMapping("/historico/veiculos/{veiculoId}")
    @PreAuthorize("hasAnyRole('GERENTE','ATENDENTE_LAVADOR')")
    public List<HistoricoResponse> historicoVeiculo(@PathVariable Long veiculoId) {
        return service.historicoVeiculo(veiculoId);
    }
}
