package com.a1acarwash.controller;

import com.a1acarwash.dto.VeiculoRequest;
import com.a1acarwash.dto.VeiculoResponse;
import com.a1acarwash.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/veiculos")
@PreAuthorize("hasAnyRole('GERENTE','ATENDENTE_LAVADOR')")
public class VeiculoController {

    private final VeiculoService veiculoService;

    public VeiculoController(VeiculoService veiculoService) {
        this.veiculoService = veiculoService;
    }

    @PostMapping
    public ResponseEntity<VeiculoResponse> cadastrar(
            @Valid @RequestBody VeiculoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(veiculoService.cadastrar(request));
    }

    @GetMapping("/placa/{placa}")
    public VeiculoResponse buscarPorPlaca(@PathVariable String placa) {
        return veiculoService.buscarPorPlaca(placa);
    }

    @GetMapping("/cliente/{clienteId}")
    public List<VeiculoResponse> listarPorCliente(@PathVariable Long clienteId) {
        return veiculoService.listarPorCliente(clienteId);
    }
}
