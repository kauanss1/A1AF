package com.a1acarwash.service;

import com.a1acarwash.config.DocumentoValidator;
import com.a1acarwash.config.JwtService;
import com.a1acarwash.config.PerfilUsuarioResolver;
import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.PerfilUsuario;
import com.a1acarwash.dto.RegistroClienteRequest;
import com.a1acarwash.repository.ClienteRepository;
import com.a1acarwash.repository.PessoaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceRegistrationTest {

    private PessoaRepository pessoaRepository;
    private ClienteRepository clienteRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        pessoaRepository = mock(PessoaRepository.class);
        clienteRepository = mock(ClienteRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        authService = new AuthService(
                pessoaRepository,
                passwordEncoder,
                jwtService,
                clienteRepository,
                new DocumentoValidator(),
                new PerfilUsuarioResolver()
        );
    }

    @Test
    void cadastraClienteComPapelDefinidoNoServidorERetornaJwt() {
        RegistroClienteRequest request = request("senha-segura", "senha-segura", true);
        when(pessoaRepository.existsByCpfIn(anyCollection())).thenReturn(false);
        when(pessoaRepository.findByEmailIgnoreCase("novo@exemplo.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senha-segura")).thenReturn("bcrypt-hash");
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken("novo@exemplo.com", PerfilUsuario.CLIENTE, null)).thenReturn("jwt-teste");

        var response = authService.registrarCliente(request);

        assertEquals("jwt-teste", response.token());
        assertEquals(PerfilUsuario.CLIENTE, response.perfil());
        assertEquals("Novo Cliente", response.nome());
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void rejeitaSenhasDiferentesAntesDePersistir() {
        var exception = assertThrows(ResponseStatusException.class,
                () -> authService.registrarCliente(request("senha-um", "senha-dois", true)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void rejeitaCpfDuplicadoComConflito() {
        when(pessoaRepository.existsByCpfIn(anyCollection())).thenReturn(true);

        var exception = assertThrows(ResponseStatusException.class,
                () -> authService.registrarCliente(request("senha-segura", "senha-segura", true)));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    private RegistroClienteRequest request(String senha, String confirmarSenha, boolean consentimento) {
        return new RegistroClienteRequest(
                "Novo Cliente",
                "529.982.247-25",
                "34999999999",
                "novo@exemplo.com",
                senha,
                confirmarSenha,
                consentimento
        );
    }
}
