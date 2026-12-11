package com.a1acarwash.controller;

import com.a1acarwash.dto.ClienteRequest;
import com.a1acarwash.dto.ClienteResponse;
import com.a1acarwash.service.ClienteService;
import com.a1acarwash.service.LgpdService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/clientes")
@PreAuthorize("hasAnyRole('GERENTE','ATENDENTE_LAVADOR')")
public class ClienteController {

    private final ClienteService clienteService;
    private final LgpdService lgpdService;

    public ClienteController(ClienteService clienteService, LgpdService lgpdService) {
        this.clienteService = clienteService;
        this.lgpdService = lgpdService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('GERENTE','ATENDENTE_LAVADOR')")
    public ResponseEntity<ClienteResponse> cadastrar(
            @Valid @RequestBody ClienteRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clienteService.cadastrar(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('GERENTE','ATENDENTE_LAVADOR')")
    public Page<ClienteResponse> listar(Pageable pageable) {
        return clienteService.listar(pageable);
    }

    @GetMapping("/{id}")
    public ClienteResponse buscar(@PathVariable Long id) {
        return clienteService.buscar(id);
    }

    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('GERENTE','ATENDENTE_LAVADOR')")
    public ClienteResponse buscarPorCpf(@RequestParam String cpf) {
        return clienteService.buscarPorCpf(cpf);
    }

    @DeleteMapping("/{id}/anonimizacao")
    @PreAuthorize("hasAnyRole('GERENTE','ATENDENTE_LAVADOR')")
    public ResponseEntity<Void> anonimizar(@PathVariable Long id) {
        lgpdService.anonimizar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/lgpd/exportacao")
    public ResponseEntity<?> exportar(@PathVariable Long id) {
        return ResponseEntity.ok(lgpdService.exportar(id));
    }
}
