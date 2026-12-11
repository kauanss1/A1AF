package com.a1acarwash.controller;

import com.a1acarwash.config.CurrentUserService;
import com.a1acarwash.dto.ClienteResponse;
import com.a1acarwash.dto.CalendarioDiaResponse;
import com.a1acarwash.dto.HistoricoResponse;
import com.a1acarwash.dto.MeuVeiculoRequest;
import com.a1acarwash.dto.OrdemServicoResponse;
import com.a1acarwash.dto.SolicitarAgendamentoRequest;
import com.a1acarwash.dto.TipoServicoResponse;
import com.a1acarwash.dto.VeiculoResponse;
import com.a1acarwash.dto.AgendamentoResponse;
import com.a1acarwash.service.AgendamentoService;
import com.a1acarwash.service.ClienteService;
import com.a1acarwash.service.OrdemServicoService;
import com.a1acarwash.service.RelatorioHistoricoService;
import com.a1acarwash.service.TipoServicoService;
import com.a1acarwash.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/cliente")
@PreAuthorize("hasRole('CLIENTE')")
public class ClienteAreaController {

    private final CurrentUserService currentUserService;
    private final ClienteService clienteService;
    private final VeiculoService veiculoService;
    private final OrdemServicoService ordemServicoService;
    private final AgendamentoService agendamentoService;
    private final RelatorioHistoricoService relatorioHistoricoService;
    private final TipoServicoService tipoServicoService;

    public ClienteAreaController(
            CurrentUserService currentUserService,
            ClienteService clienteService,
            VeiculoService veiculoService,
            OrdemServicoService ordemServicoService,
            AgendamentoService agendamentoService,
            RelatorioHistoricoService relatorioHistoricoService,
            TipoServicoService tipoServicoService
    ) {
        this.currentUserService = currentUserService;
        this.clienteService = clienteService;
        this.veiculoService = veiculoService;
        this.ordemServicoService = ordemServicoService;
        this.agendamentoService = agendamentoService;
        this.relatorioHistoricoService = relatorioHistoricoService;
        this.tipoServicoService = tipoServicoService;
    }

    @GetMapping("/perfil")
    public ClienteResponse perfil(Authentication authentication) {
        return clienteService.buscar(currentUserService.getId(authentication));
    }

    @GetMapping("/veiculos")
    public List<VeiculoResponse> veiculos(Authentication authentication) {
        return veiculoService.listarPorCliente(currentUserService.getId(authentication));
    }

    @GetMapping("/servicos-ativos")
    public List<TipoServicoResponse> servicosAtivos() {
        return tipoServicoService.listarAtivos();
    }

    @GetMapping("/horarios-disponiveis")
    public List<java.time.LocalDateTime> horariosDisponiveis(
            @RequestParam LocalDate data,
            @RequestParam List<Long> servicoIds,
            @RequestParam(defaultValue = "false") boolean modoDemo
    ) {
        return agendamentoService.horariosDisponiveis(data, servicoIds, modoDemo);
    }

    @GetMapping("/calendario")
    public List<CalendarioDiaResponse> calendario(
            @RequestParam String mes
    ) {
        try {
            return agendamentoService.calendario(YearMonth.parse(mes));
        } catch (DateTimeParseException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O mes deve estar no formato AAAA-MM.");
        }
    }

    @PostMapping("/agendamentos")
    public ResponseEntity<AgendamentoResponse> solicitarAgendamento(
            @Valid @RequestBody SolicitarAgendamentoRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                agendamentoService.solicitar(currentUserService.getId(authentication), request));
    }

    @PostMapping("/veiculos")
    public ResponseEntity<VeiculoResponse> cadastrarVeiculo(
            @Valid @RequestBody MeuVeiculoRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                veiculoService.cadastrarParaCliente(request, currentUserService.getId(authentication)));
    }

    @DeleteMapping("/veiculos/{veiculoId}")
    public ResponseEntity<Void> removerVeiculo(
            @PathVariable Long veiculoId,
            Authentication authentication
    ) {
        veiculoService.removerDoCliente(veiculoId, currentUserService.getId(authentication));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/ordens")
    public List<OrdemServicoResponse> ordens(Authentication authentication) {
        return ordemServicoService.consultarPorCliente(currentUserService.getId(authentication));
    }

    @GetMapping("/ordens/{id}")
    public OrdemServicoResponse ordem(@PathVariable Long id, Authentication authentication) {
        validarProprietarioOS(id, authentication);
        return ordemServicoService.buscarResponse(id);
    }

    @DeleteMapping("/ordens/{id}")
    public ResponseEntity<Void> cancelarOrdem(@PathVariable Long id, Authentication authentication) {
        validarProprietarioOS(id, authentication);
        ordemServicoService.cancelarComoCliente(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/agendamentos")
    public List<AgendamentoResponse> agendamentos(Authentication authentication) {
        return agendamentoService.consultarPorCliente(currentUserService.getId(authentication));
    }

    @DeleteMapping("/agendamentos/{id}")
    public ResponseEntity<Void> cancelarAgendamento(@PathVariable Long id, Authentication authentication) {
        Long clienteId = currentUserService.getId(authentication);
        // Valida que o agendamento pertence ao cliente autenticado
        Long donoAgendamento = agendamentoService.buscarClienteId(id);
        if (!clienteId.equals(donoAgendamento)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Acesso permitido somente aos proprios agendamentos.");
        }
        agendamentoService.cancelar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/historico")
    public List<HistoricoResponse> historico(Authentication authentication) {
        return relatorioHistoricoService.historicoCliente(currentUserService.getId(authentication));
    }

    private void validarProprietarioOS(Long ordemId, Authentication authentication) {
        Long clienteAutenticado = currentUserService.getId(authentication);
        if (!clienteAutenticado.equals(ordemServicoService.buscarClienteId(ordemId))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso permitido somente as proprias ordens.");
        }
    }
}
