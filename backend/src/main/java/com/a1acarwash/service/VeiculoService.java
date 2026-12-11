package com.a1acarwash.service;

import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.StatusAgendamento;
import com.a1acarwash.domain.StatusOS;
import com.a1acarwash.domain.Veiculo;
import com.a1acarwash.dto.MeuVeiculoRequest;
import com.a1acarwash.dto.VeiculoRequest;
import com.a1acarwash.dto.VeiculoResponse;
import com.a1acarwash.repository.AgendamentoRepository;
import com.a1acarwash.repository.ClienteRepository;
import com.a1acarwash.repository.OrdemServicoRepository;
import com.a1acarwash.repository.VeiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final ClienteRepository clienteRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final OrdemServicoRepository ordemServicoRepository;

    public VeiculoService(
            VeiculoRepository veiculoRepository,
            ClienteRepository clienteRepository,
            AgendamentoRepository agendamentoRepository,
            OrdemServicoRepository ordemServicoRepository
    ) {
        this.veiculoRepository = veiculoRepository;
        this.clienteRepository = clienteRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.ordemServicoRepository = ordemServicoRepository;
    }

    @Transactional
    public VeiculoResponse cadastrar(VeiculoRequest request) {
        Cliente cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente nao encontrado."
                ));
        String placa = request.placa().trim().toUpperCase();
        if (veiculoRepository.findByPlacaIgnoreCase(placa).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Placa ja cadastrada."
            );
        }

        Veiculo veiculo = new Veiculo();
        veiculo.setPlaca(placa);
        veiculo.setModelo(request.modelo());
        veiculo.setCor(request.cor());
        veiculo.setCliente(cliente);
        veiculo.cadastrar();
        veiculo = veiculoRepository.save(veiculo);
        return map(veiculo);
    }

    @Transactional
    public VeiculoResponse cadastrarParaCliente(MeuVeiculoRequest request, Long clienteId) {
        return cadastrar(new VeiculoRequest(
                request.placa(),
                request.modelo(),
                request.cor(),
                clienteId
        ));
    }

    @Transactional
    public void removerDoCliente(Long veiculoId, Long clienteId) {
        Veiculo veiculo = veiculoRepository.findByIdAndClienteId(veiculoId, clienteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Veiculo nao encontrado para este cliente."
                ));
        if (ordemServicoRepository.existsByVeiculoIdAndStatusIn(
                veiculoId,
                List.of(StatusOS.AGUARDANDO, StatusOS.EM_LAVAGEM, StatusOS.PRONTO)
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Veiculo possui uma ordem de servico ativa e nao pode ser removido."
            );
        }
        if (agendamentoRepository.existsByVeiculoIdAndStatusIn(
                veiculoId,
                List.of(StatusAgendamento.AGENDADO, StatusAgendamento.CONFIRMADO)
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Veiculo possui um agendamento ativo e nao pode ser removido."
            );
        }
        veiculoRepository.delete(veiculo);
    }

    @Transactional(readOnly = true)
    public VeiculoResponse buscarPorPlaca(String placa) {
        return map(veiculoRepository.findByPlacaIgnoreCase(placa.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Veiculo nao encontrado."
                )));
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponse> listarPorCliente(Long clienteId) {
        return veiculoRepository.findByClienteId(clienteId).stream()
                .map(this::map)
                .toList();
    }

    private VeiculoResponse map(Veiculo veiculo) {
        return new VeiculoResponse(
                veiculo.getId(),
                veiculo.getPlaca(),
                veiculo.getModelo(),
                veiculo.getCor(),
                veiculo.getCliente().getId()
        );
    }
}
