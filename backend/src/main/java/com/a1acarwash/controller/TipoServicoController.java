package com.a1acarwash.controller;

import com.a1acarwash.dto.TipoServicoRequest;
import com.a1acarwash.dto.TipoServicoResponse;
import com.a1acarwash.service.TipoServicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/tipos-servico")
public class TipoServicoController {

    private final TipoServicoService tipoServicoService;

    public TipoServicoController(TipoServicoService tipoServicoService) {
        this.tipoServicoService = tipoServicoService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<TipoServicoResponse> listar() {
        return tipoServicoService.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public TipoServicoResponse buscar(@PathVariable Long id) {
        return tipoServicoService.buscar(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('GERENTE')")
    public ResponseEntity<TipoServicoResponse> cadastrar(
            @Valid @RequestBody TipoServicoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tipoServicoService.cadastrar(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('GERENTE')")
    public TipoServicoResponse editar(
            @PathVariable Long id,
            @Valid @RequestBody TipoServicoRequest request
    ) {
        return tipoServicoService.editar(id, request);
    }

    @PatchMapping("/{id}/ativo")
    @PreAuthorize("hasRole('GERENTE')")
    public TipoServicoResponse alterarAtivo(
            @PathVariable Long id,
            @RequestParam boolean ativo
    ) {
        return tipoServicoService.alterarAtivo(id, ativo);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('GERENTE')")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        tipoServicoService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
