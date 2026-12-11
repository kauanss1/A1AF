package com.a1acarwash.controller;

import com.a1acarwash.dto.LoginRequest;
import com.a1acarwash.dto.LoginResponse;
import com.a1acarwash.dto.RegistroClienteRequest;
import com.a1acarwash.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.servlet.http.HttpServletRequest;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final long RATE_WINDOW_MILLIS = 60_000;
    private static final int MAX_REGISTRATIONS_PER_WINDOW = 5;
    private final AuthService authService;
    private final ConcurrentMap<String, RegistrationWindow> registrationWindows =
            new ConcurrentHashMap<>();

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/registro-cliente")
    @PreAuthorize("permitAll()")
    public ResponseEntity<LoginResponse> registrarCliente(
            @Valid @RequestBody RegistroClienteRequest request,
            HttpServletRequest httpRequest
    ) {
        aplicarLimite(httpRequest.getRemoteAddr());
        return ResponseEntity.status(201).body(authService.registrarCliente(request));
    }

    private void aplicarLimite(String ip) {
        long agora = System.currentTimeMillis();
        RegistrationWindow janela = registrationWindows.compute(ip, (key, atual) ->
                atual == null || agora - atual.inicio >= RATE_WINDOW_MILLIS
                        ? new RegistrationWindow(agora, 1)
                        : new RegistrationWindow(atual.inicio, atual.quantidade + 1));
        if (janela.quantidade > MAX_REGISTRATIONS_PER_WINDOW) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.TOO_MANY_REQUESTS,
                    "Muitas tentativas de cadastro. Aguarde um minuto."
            );
        }
    }

    private record RegistrationWindow(long inicio, int quantidade) {
    }
}
