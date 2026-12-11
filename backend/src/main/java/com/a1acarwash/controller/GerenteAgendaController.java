package com.a1acarwash.controller;

import com.a1acarwash.dto.ExcecaoAgendaRequest;
import com.a1acarwash.dto.ExcecaoAgendaResponse;
import com.a1acarwash.dto.HorarioFuncionamentoRequest;
import com.a1acarwash.dto.HorarioFuncionamentoResponse;
import com.a1acarwash.service.AgendaConfiguracaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/gerente/agenda")
@PreAuthorize("hasRole('GERENTE')")
public class GerenteAgendaController {

    private final AgendaConfiguracaoService service;

    public GerenteAgendaController(AgendaConfiguracaoService service) {
        this.service = service;
    }

    @GetMapping("/horarios-funcionamento")
    public List<HorarioFuncionamentoResponse> horariosFuncionamento() {
        return service.listarHorarios();
    }

    @PutMapping("/horarios-funcionamento")
    public List<HorarioFuncionamentoResponse> atualizarHorarios(
            @Valid @RequestBody List<@Valid HorarioFuncionamentoRequest> request
    ) {
        return service.atualizarHorarios(request);
    }

    @GetMapping("/excecoes")
    public List<ExcecaoAgendaResponse> excecoes() {
        return service.listarExcecoes();
    }

    @PostMapping("/excecoes")
    public ResponseEntity<ExcecaoAgendaResponse> criarExcecao(
            @Valid @RequestBody ExcecaoAgendaRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarExcecao(request));
    }

    @DeleteMapping("/excecoes/{id}")
    public ResponseEntity<Void> removerExcecao(@PathVariable Long id) {
        service.removerExcecao(id);
        return ResponseEntity.noContent().build();
    }
}
