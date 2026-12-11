package com.a1acarwash.service;

import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.ItemServico;
import com.a1acarwash.domain.LavadorAtendente;
import com.a1acarwash.domain.OrdemServico;
import com.a1acarwash.domain.StatusFuncionario;
import com.a1acarwash.domain.StatusOS;
import com.a1acarwash.domain.StatusPagamento;
import com.a1acarwash.domain.Veiculo;
import com.a1acarwash.dto.AtualizarStatusRequest;
import com.a1acarwash.dto.DescontoRequest;
import com.a1acarwash.dto.OrdemServicoResponse;
import com.a1acarwash.repository.LavadorAtendenteRepository;
import com.a1acarwash.repository.OrdemServicoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrdemServicoService {

    private final OrdemServicoRepository ordemServicoRepository;
    private final LavadorAtendenteRepository lavadorRepository;

    public OrdemServicoService(
            OrdemServicoRepository ordemServicoRepository,
            LavadorAtendenteRepository lavadorRepository
    ) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.lavadorRepository = lavadorRepository;
    }

    @Transactional
    public OrdemServicoResponse atualizarStatus(
            Long id,
            AtualizarStatusRequest request
    ) {
        OrdemServico os = buscar(id);

        // Atribuir lavador se informado e OS ainda nao tiver um
        if (request.lavadorAtendenteId() != null && os.getLavadorAtendente() == null) {
            LavadorAtendente lavador = lavadorRepository.findById(request.lavadorAtendenteId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Lavador nao encontrado."));
            if (!lavador.isAtivo() || lavador.getStatus() != StatusFuncionario.DISPONIVEL) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Lavador nao esta disponivel.");
            }
            os.setLavadorAtendente(lavador);
            lavador.setStatus(StatusFuncionario.OCUPADO);
        }

        if (request.status() == StatusOS.CANCELADO) {
            os.cancelar();
            liberarRecursos(os);
        } else {
            validarTransicao(os.getStatus(), request.status());
            if (request.status() == StatusOS.EM_LAVAGEM
                    && os.getLavadorAtendente() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "OS sem lavador nao pode iniciar. Atribua um lavador antes."
                );
            }
            if (request.status() == StatusOS.FINALIZADO
                    && os.getStatus() != StatusOS.PRONTO) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Somente OS PRONTO pode seguir para finalizacao."
                );
            }
            os.atualizarStatus(request.status());
        }
        return map(ordemServicoRepository.save(os));
    }

    @Transactional
    public void cancelar(Long id) {
        OrdemServico os = buscar(id);
        if (os.getStatus() == StatusOS.FINALIZADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "OS finalizada nao pode ser cancelada.");
        }
        if (os.getPagamento() != null
                && os.getPagamento().getStatus() == StatusPagamento.APROVADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "OS com pagamento aprovado nao pode ser cancelada."
            );
        }
        os.cancelar();
        liberarRecursos(os);
    }

    @Transactional
    public void cancelarComoCliente(Long id) {
        OrdemServico os = buscar(id);
        if (os.getStatus() != StatusOS.AGUARDANDO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "O servico ja foi iniciado e nao pode ser cancelado pelo cliente."
            );
        }
        if (os.getAgendamento() != null
                && os.getAgendamento().getDataHora().isBefore(LocalDateTime.now().plusHours(1))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cancelamento exige ao menos 1 hora de antecedencia."
            );
        }
        cancelar(id);
    }

    private void liberarRecursos(OrdemServico os) {
        if (os.getLavadorAtendente() != null) {
            os.getLavadorAtendente().setStatus(StatusFuncionario.DISPONIVEL);
        }
        if (os.getAgendamento() != null) {
            os.getAgendamento().cancelar();
        }
    }

    @Transactional(readOnly = true)
    public OrdemServicoResponse buscarResponse(Long id) {
        return map(buscar(id));
    }

    @Transactional
    public OrdemServicoResponse aplicarDesconto(Long id, DescontoRequest request) {
        OrdemServico os = buscar(id);
        if (os.getStatus() == StatusOS.FINALIZADO || os.getStatus() == StatusOS.CANCELADO
                || (os.getPagamento() != null
                && os.getPagamento().getStatus() == StatusPagamento.APROVADO)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Descontos so podem ser aplicados antes da finalizacao."
            );
        }
        java.math.BigDecimal subtotal = os.getItensServico().stream()
                .map(ItemServico::calcularSubtotal)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        if (request.desconto().compareTo(java.math.BigDecimal.ZERO) < 0
                || request.desconto().compareTo(subtotal) >= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O desconto deve ser maior ou igual a zero e menor que o subtotal."
            );
        }
        os.setDesconto(request.desconto());
        os.calcularValorTotal();
        return map(ordemServicoRepository.save(os));
    }

    @Transactional(readOnly = true)
    public Long buscarClienteId(Long id) {
        return buscar(id).getCliente().getId();
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> consultarPorCliente(Long clienteId) {
        return ordemServicoRepository.findByClienteId(clienteId).stream()
                .map(this::map)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> consultarPorStatus(StatusOS status) {
        return ordemServicoRepository.findByStatus(status).stream().map(this::map).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> consultarFilaLavador(Long lavadorId) {
        List<OrdemServico> fila = ordemServicoRepository
                .findByStatusAndLavadorAtendenteIsNullOrderByDataHoraAsc(StatusOS.AGUARDANDO);
        List<OrdemServico> minhas = ordemServicoRepository
                .findByLavadorAtendenteIdAndStatusInOrderByDataHoraAsc(
                        lavadorId,
                        List.of(StatusOS.AGUARDANDO, StatusOS.EM_LAVAGEM, StatusOS.PRONTO)
                );
        return java.util.stream.Stream.concat(fila.stream(), minhas.stream())
                .distinct()
                .map(this::map)
                .toList();
    }

    @Transactional
    public OrdemServicoResponse aceitarDaFila(Long id, Long lavadorId) {
        OrdemServico os = buscar(id);
        LavadorAtendente lavador = lavadorRepository.findById(lavadorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lavador nao encontrado."));
        if (os.getStatus() != StatusOS.AGUARDANDO
                || (os.getLavadorAtendente() != null
                && !os.getLavadorAtendente().getId().equals(lavadorId))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta OS nao esta disponivel na fila.");
        }
        boolean jaAtribuidaAoLavador = os.getLavadorAtendente() != null
                && os.getLavadorAtendente().getId().equals(lavadorId);
        boolean outraOSAtiva = ordemServicoRepository
                .findByLavadorAtendenteIdAndStatusInOrderByDataHoraAsc(
                        lavadorId,
                        List.of(StatusOS.EM_LAVAGEM, StatusOS.PRONTO)
                ).stream()
                .anyMatch(ativa -> !ativa.getId().equals(id));
        if (outraOSAtiva) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Conclua e receba o pagamento da OS atual antes de aceitar outra.");
        }
        if (!lavador.isAtivo()
                || (lavador.getStatus() != StatusFuncionario.DISPONIVEL && !jaAtribuidaAoLavador)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Voce precisa estar disponivel para aceitar uma OS.");
        }
        os.setLavadorAtendente(lavador);
        lavador.setStatus(StatusFuncionario.OCUPADO);
        os.atualizarStatus(StatusOS.EM_LAVAGEM);
        if (os.getAgendamento() != null) {
            os.getAgendamento().setLavadorAtendente(lavador);
        }
        return map(ordemServicoRepository.save(os));
    }

    @Transactional
    public OrdemServicoResponse concluirComoLavador(Long id, Long lavadorId) {
        OrdemServico os = buscar(id);
        if (os.getLavadorAtendente() == null || !os.getLavadorAtendente().getId().equals(lavadorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta OS nao pertence a voce.");
        }
        if (os.getStatus() != StatusOS.EM_LAVAGEM) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente uma OS em lavagem pode ser concluida.");
        }
        os.atualizarStatus(StatusOS.PRONTO);
        return map(ordemServicoRepository.save(os));
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> consultarPorPlaca(String placa) {
        return ordemServicoRepository.findByVeiculoPlacaContainingIgnoreCase(placa)
                .stream().map(this::map).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> consultarPorCpf(String cpf) {
        return ordemServicoRepository.findByClienteCpf(cpf)
                .stream().map(this::map).toList();
    }

    private OrdemServico buscar(Long id) {
        return ordemServicoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ordem de servico nao encontrada."
                ));
    }

    private void validarTransicao(StatusOS atual, StatusOS novo) {
        if (atual == StatusOS.FINALIZADO || atual == StatusOS.CANCELADO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OS finalizada ou cancelada nao pode ser alterada."
            );
        }
        boolean valida = switch (atual) {
            case AGUARDANDO -> novo == StatusOS.EM_LAVAGEM || novo == StatusOS.CANCELADO;
            case EM_LAVAGEM -> novo == StatusOS.PRONTO;
            case PRONTO -> novo == StatusOS.FINALIZADO;
            default -> false;
        };
        if (!valida) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transicao invalida de " + atual + " para " + novo + "."
            );
        }
    }

    private OrdemServicoResponse map(OrdemServico os) {
        int duracao = os.getItensServico().stream()
                .mapToInt(item -> item.getTipoServico().getDuracaoMin()
                        * item.getQuantidade())
                .sum();
        return new OrdemServicoResponse(
                os.getId(),
                os.getDataHora(),
                os.getStatus(),
                os.getValorTotal(),
                os.getDesconto(),
                duracao,
                os.getCliente().getId(),
                os.getVeiculo().getId(),
                os.getLavadorAtendente() == null
                        ? null
                        : os.getLavadorAtendente().getId(),
                os.getCliente().getNome(),
                os.getVeiculo().getPlaca() + " · " + os.getVeiculo().getModelo(),
                os.getItensServico().stream()
                        .map(item -> item.getTipoServico().getDescricao())
                        .toList()
        );
    }
}
