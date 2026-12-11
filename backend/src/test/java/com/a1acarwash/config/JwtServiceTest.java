package com.a1acarwash.config;

import com.a1acarwash.domain.PerfilUsuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    @Test
    void deveGerarJwtValidoComPerfil() {
        JwtService service = new JwtService(
                "chave-teste-a1a-car-wash-com-32-bytes!",
                3600
        );
        String token = service.generateToken("cliente@a1acarwash.com.br", PerfilUsuario.CLIENTE, 101L);

        assertTrue(service.isValid(token));
        assertEquals("cliente@a1acarwash.com.br", service.extractEmail(token));
        assertEquals("CLIENTE", service.extractRole(token));
    }
}
