package com.a1acarwash.controller;

import com.a1acarwash.config.CurrentUserService;
import com.a1acarwash.dto.OrdemServicoResponse;
import com.a1acarwash.service.OrdemServicoService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/lavador")
@PreAuthorize("hasRole('ATENDENTE_LAVADOR')")
public class LavadorAreaController {

    private final CurrentUserService currentUserService;
    private final OrdemServicoService ordemServicoService;

    public LavadorAreaController(
            CurrentUserService currentUserService,
            OrdemServicoService ordemServicoService
    ) {
        this.currentUserService = currentUserService;
        this.ordemServicoService = ordemServicoService;
    }

    @GetMapping("/ordens")
    public List<OrdemServicoResponse> ordens(Authentication authentication) {
        return ordemServicoService.consultarFilaLavador(currentUserService.getId(authentication));
    }

    @PatchMapping("/ordens/{id}/aceitar")
    public OrdemServicoResponse aceitar(@PathVariable Long id, Authentication authentication) {
        return ordemServicoService.aceitarDaFila(id, currentUserService.getId(authentication));
    }

    @PatchMapping("/ordens/{id}/concluir")
    public OrdemServicoResponse concluir(@PathVariable Long id, Authentication authentication) {
        return ordemServicoService.concluirComoLavador(id, currentUserService.getId(authentication));
    }
}
