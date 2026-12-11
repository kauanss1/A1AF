package com.a1acarwash.controller;

import com.a1acarwash.dto.AgendamentoRequest;
import com.a1acarwash.dto.AgendamentoResponse;
import com.a1acarwash.dto.AtendimentoPresencialRequest;
import com.a1acarwash.service.AgendamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/agendamentos")
@PreAuthorize("hasAnyRole('GERENTE','ATENDENTE_LAVADOR')")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @GetMapping
    public java.util.List<AgendamentoResponse> listar() {
        return service.listarParaEquipe();
    }

    @PostMapping
    public ResponseEntity<AgendamentoResponse> agendar(@Valid @RequestBody AgendamentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.agendar(request));
    }

    @PostMapping("/presencial")
    public ResponseEntity<AgendamentoResponse> atendimentoPresencial(
            @Valid @RequestBody AtendimentoPresencialRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                service.atendimentoPresencial(request.clienteId(), request.veiculoId(), request.servicoIds())
        );
    }

    @PatchMapping("/{id}/confirmar")
    public AgendamentoResponse confirmar(@PathVariable Long id) {
        return service.confirmar(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        service.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}
