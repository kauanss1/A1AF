package com.a1acarwash.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Aes256ServiceTest {

    @Test
    void criptografaEDecriptografaComAes256Gcm() {
        Aes256Service service =
                new Aes256Service("chave-teste-a1a-car-wash-com-32-caracteres");

        String cifrado = service.encrypt("referencia-sensivel");

        assertEquals("referencia-sensivel", service.decrypt(cifrado));
    }
}
