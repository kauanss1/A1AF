package com.a1acarwash.controller;

import com.a1acarwash.dto.LavadorAtendenteRequest;
import com.a1acarwash.dto.LavadorAtendenteResponse;
import com.a1acarwash.service.FuncionarioService;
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
@RequestMapping("/funcionarios")
@PreAuthorize("hasRole('GERENTE')")
public class FuncionarioController {

    private final FuncionarioService funcionarioService;

    public FuncionarioController(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    @GetMapping
    public List<LavadorAtendenteResponse> listar() {
        return funcionarioService.listar();
    }

    @GetMapping("/{id}")
    public LavadorAtendenteResponse buscar(@PathVariable Long id) {
        return funcionarioService.buscarResponse(id);
    }

    @PostMapping
    public ResponseEntity<LavadorAtendenteResponse> cadastrar(
            @Valid @RequestBody LavadorAtendenteRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(funcionarioService.cadastrarFuncionario(request));
    }

    @PutMapping("/{id}")
    public LavadorAtendenteResponse editar(
            @PathVariable Long id,
            @Valid @RequestBody LavadorAtendenteRequest request
    ) {
        return funcionarioService.editarFuncionario(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        funcionarioService.desativarFuncionario(id);
        return ResponseEntity.noContent().build();
    }
}
