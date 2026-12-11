package com.a1acarwash.service;

import com.a1acarwash.config.JwtService;
import com.a1acarwash.domain.Pessoa;
import com.a1acarwash.dto.LoginRequest;
import com.a1acarwash.dto.LoginResponse;
import com.a1acarwash.dto.RegistroClienteRequest;
import com.a1acarwash.config.DocumentoValidator;
import com.a1acarwash.config.PerfilUsuarioResolver;
import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.PerfilUsuario;
import com.a1acarwash.repository.ClienteRepository;
import com.a1acarwash.repository.PessoaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;

@Service
public class AuthService {

    private final PessoaRepository pessoaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ClienteRepository clienteRepository;
    private final DocumentoValidator documentoValidator;
    private final PerfilUsuarioResolver perfilUsuarioResolver;

    public AuthService(
            PessoaRepository pessoaRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            ClienteRepository clienteRepository,
            DocumentoValidator documentoValidator,
            PerfilUsuarioResolver perfilUsuarioResolver
    ) {
        this.pessoaRepository = pessoaRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.clienteRepository = clienteRepository;
        this.documentoValidator = documentoValidator;
        this.perfilUsuarioResolver = perfilUsuarioResolver;
    }

    public LoginResponse login(LoginRequest request) {
        Pessoa pessoa = pessoaRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Credenciais invalidas."
                ));

        if (!pessoa.isAtivo() || !passwordEncoder.matches(request.senha(), pessoa.getSenha())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais invalidas.");
        }

        PerfilUsuario perfil = perfilUsuarioResolver.resolver(pessoa)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Tipo de usuario sem permissao configurada."
                ));
        String token = jwtService.generateToken(pessoa.getEmail(), perfil, pessoa.getId());
        return new LoginResponse(token, perfil, pessoa.getNome(), pessoa.getId());
    }

    public LoginResponse registrarCliente(RegistroClienteRequest request) {
        String cpf = request.cpf().replaceAll("\\D", "");
        try {
            documentoValidator.validarCpf(cpf);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
        if (!request.senha().equals(request.confirmarSenha())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "As senhas nao conferem.");
        }
        if (pessoaRepository.existsByCpfIn(List.of(cpf, formatarCpf(cpf)))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este CPF ja esta cadastrado.");
        }
        if (pessoaRepository.findByEmailIgnoreCase(request.email()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este e-mail ja esta cadastrado.");
        }

        Cliente cliente = new Cliente();
        cliente.setNome(request.nome().trim());
        cliente.setCpf(formatarCpf(cpf));
        cliente.setTelefone(request.telefone().trim());
        cliente.setEmail(request.email().trim().toLowerCase());
        cliente.setSenha(passwordEncoder.encode(request.senha()));
        cliente.setPerfil(PerfilUsuario.CLIENTE);
        cliente.setAtivo(true);
        cliente.setDataCadastro(LocalDate.now());
        cliente.setConsentimentoLGPD(true);
        cliente = clienteRepository.save(cliente);

        String token = jwtService.generateToken(
                cliente.getEmail(), PerfilUsuario.CLIENTE, cliente.getId());
        return new LoginResponse(token, PerfilUsuario.CLIENTE, cliente.getNome(), cliente.getId());
    }

    private String formatarCpf(String cpf) {
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "."
                + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }
}
