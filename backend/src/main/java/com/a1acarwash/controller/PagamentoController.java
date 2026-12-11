package com.a1acarwash.controller;

import com.a1acarwash.dto.PagamentoRequest;
import com.a1acarwash.dto.PagamentoResponse;
import com.a1acarwash.service.PagamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pagamentos")
@PreAuthorize("hasAnyRole('GERENTE','ATENDENTE_LAVADOR')")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping("/ordens/{ordemServicoId}")
    public PagamentoResponse processar(
            @PathVariable Long ordemServicoId,
            @Valid @RequestBody PagamentoRequest request
    ) {
        return pagamentoService.processar(ordemServicoId, request);
    }

    @GetMapping("/{id}")
    public PagamentoResponse buscar(@PathVariable Long id) {
        return pagamentoService.buscar(id);
    }

    @GetMapping("/{id}/comprovante.pdf")
    public ResponseEntity<byte[]> comprovante(@PathVariable Long id) {
        byte[] pdf = pagamentoService.gerarComprovante(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=comprovante-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
