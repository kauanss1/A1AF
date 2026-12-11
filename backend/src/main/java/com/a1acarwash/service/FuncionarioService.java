package com.a1acarwash.service;

import com.a1acarwash.domain.PerfilUsuario;
import com.a1acarwash.domain.StatusFuncionario;
import com.a1acarwash.domain.LavadorAtendente;
import com.a1acarwash.dto.LavadorAtendenteRequest;
import com.a1acarwash.dto.LavadorAtendenteResponse;
import com.a1acarwash.repository.LavadorAtendenteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.a1acarwash.config.DocumentoValidator;

import java.util.List;

@Service
public class FuncionarioService {

    private final LavadorAtendenteRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final DocumentoValidator documentoValidator;

    public FuncionarioService(
            LavadorAtendenteRepository repository,
            PasswordEncoder passwordEncoder,
            DocumentoValidator documentoValidator
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.documentoValidator = documentoValidator;
    }

    @Transactional
    public LavadorAtendenteResponse cadastrarFuncionario(LavadorAtendenteRequest request) {
        try {
            documentoValidator.validarCpf(request.cpf());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
        LavadorAtendente lavador = new LavadorAtendente();
        aplicarDados(lavador, request);
        lavador.setPerfil(PerfilUsuario.ATENDENTE_LAVADOR);
        lavador.setAtivo(true);
        lavador.setSenha(passwordEncoder.encode(request.senha()));
        lavador = repository.save(lavador);
        return map(lavador);
    }

    @Transactional
    public LavadorAtendenteResponse editarFuncionario(
            Long id,
            LavadorAtendenteRequest request
    ) {
        LavadorAtendente lavador = buscar(id);
        aplicarDados(lavador, request);
        lavador.setSenha(passwordEncoder.encode(request.senha()));
        return map(repository.save(lavador));
    }

    @Transactional
    public void desativarFuncionario(Long id) {
        LavadorAtendente lavador = buscar(id);
        lavador.setStatus(StatusFuncionario.INATIVO);
        lavador.setAtivo(false);
    }

    @Transactional(readOnly = true)
    public LavadorAtendenteResponse buscarResponse(Long id) {
        return map(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<LavadorAtendenteResponse> listar() {
        return repository.findAll().stream().map(this::map).toList();
    }

    private LavadorAtendente buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Funcionario nao encontrado."
                ));
    }

    private void aplicarDados(
            LavadorAtendente lavador,
            LavadorAtendenteRequest request
    ) {
        lavador.setNome(request.nome());
        lavador.setCpf(request.cpf());
        lavador.setTelefone(request.telefone());
        lavador.setEmail(request.email());
        lavador.setSalario(request.salario());
        lavador.setDataAdmissao(request.dataAdmissao());
        lavador.setEspecialidade(request.especialidade());
        lavador.setStatus(request.status());
    }

    private LavadorAtendenteResponse map(LavadorAtendente lavador) {
        return new LavadorAtendenteResponse(
                lavador.getId(),
                lavador.getNome(),
                lavador.getCpf(),
                lavador.getTelefone(),
                lavador.getEmail(),
                lavador.getSalario(),
                lavador.getEspecialidade(),
                lavador.getStatus(),
                lavador.isAtivo()
        );
    }
}
