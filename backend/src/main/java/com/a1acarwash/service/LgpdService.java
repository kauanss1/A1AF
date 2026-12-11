package com.a1acarwash.service;

import com.a1acarwash.domain.Cliente;
import com.a1acarwash.repository.ClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class LgpdService {

    private final ClienteRepository clienteRepository;

    public LgpdService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public void anonimizar(Long clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente nao encontrado."
                ));
        String identificador = "ANON-" + clienteId;
        cliente.setNome("ANONIMIZADO");
        cliente.setCpf(identificador);
        cliente.setTelefone("000000000");
        cliente.setEmail(identificador.toLowerCase() + "@anonimo.local");
        cliente.setAtivo(false);
        cliente.setConsentimentoLGPD(false);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> exportar(Long clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente nao encontrado."));
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("id", cliente.getId());
        dados.put("nome", cliente.getNome());
        dados.put("cpf", cliente.getCpf());
        dados.put("telefone", cliente.getTelefone());
        dados.put("email", cliente.getEmail());
        dados.put("dataCadastro", cliente.getDataCadastro());
        dados.put("consentimentoLGPD", cliente.isConsentimentoLGPD());
        dados.put("veiculos", cliente.getVeiculos().stream().map(veiculo ->
                Map.of("id", veiculo.getId(), "placa", veiculo.getPlaca(),
                        "modelo", veiculo.getModelo(), "cor", veiculo.getCor())).toList());
        return dados;
    }
}
