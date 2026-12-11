package com.a1acarwash.service;

import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.PerfilUsuario;
import com.a1acarwash.dto.ClienteRequest;
import com.a1acarwash.dto.ClienteResponse;
import com.a1acarwash.repository.ClienteRepository;
import com.a1acarwash.repository.PessoaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import com.a1acarwash.config.DocumentoValidator;

@Service
public class ClienteService {

    private final ClienteRepository repository;
    private final PessoaRepository pessoaRepository;
    private final PasswordEncoder passwordEncoder;
    private final DocumentoValidator documentoValidator;

    public ClienteService(
            ClienteRepository repository,
            PessoaRepository pessoaRepository,
            PasswordEncoder passwordEncoder,
            DocumentoValidator documentoValidator
    ) {
        this.repository = repository;
        this.pessoaRepository = pessoaRepository;
        this.passwordEncoder = passwordEncoder;
        this.documentoValidator = documentoValidator;
    }

    @Transactional
    public ClienteResponse cadastrar(ClienteRequest request) {
        try {
            documentoValidator.validarCpf(request.cpf());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
        if (Boolean.FALSE.equals(request.consentimentoLGPD())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Consentimento LGPD obrigatorio."
            );
        }
        if (pessoaRepository.findByCpf(request.cpf()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este CPF ja esta cadastrado."
            );
        }
        if (pessoaRepository.findByEmailIgnoreCase(request.email()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este e-mail ja esta cadastrado."
            );
        }

        Cliente cliente = new Cliente();
        cliente.setNome(request.nome());
        cliente.setCpf(request.cpf());
        cliente.setTelefone(request.telefone());
        cliente.setEmail(request.email());
        cliente.setSenha(passwordEncoder.encode(request.senha()));
        cliente.setPerfil(PerfilUsuario.CLIENTE);
        cliente.setAtivo(true);
        cliente.setDataCadastro(LocalDate.now());
        cliente.setConsentimentoLGPD(true);
        cliente.cadastrar();
        cliente = repository.save(cliente);
        return map(cliente);
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorCpf(String cpf) {
        return map(repository.findByCpf(cpf)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente nao encontrado."
                )));
    }

    @Transactional(readOnly = true)
    public Page<ClienteResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(this::map);
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscar(Long id) {
        return map(repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente nao encontrado."
                )));
    }

    private ClienteResponse map(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                mascararCpf(cliente.getCpf()),
                cliente.getTelefone(),
                cliente.getEmail(),
                cliente.getDataCadastro(),
                cliente.isConsentimentoLGPD()
        );
    }

    private String mascararCpf(String cpf) {
        if (cpf == null || cpf.length() < 11) {
            return "***";
        }
        String digitos = cpf.replaceAll("\\D", "");
        if (digitos.length() != 11) {
            return "***";
        }
        return "***." + digitos.substring(3, 6) + "." + digitos.substring(6, 9) + "-**";
    }
}
