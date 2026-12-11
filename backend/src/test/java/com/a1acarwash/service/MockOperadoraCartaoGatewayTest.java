package com.a1acarwash.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MockOperadoraCartaoGatewayTest {

    private final MockOperadoraCartaoGateway gateway =
            new MockOperadoraCartaoGateway();

    @Test
    void aprovaValorValidoAteLimiteMock() {
        assertTrue(gateway.autorizarPagamento(new BigDecimal("5000.00")));
    }

    @Test
    void recusaValorZeroOuAcimaDoLimite() {
        assertFalse(gateway.autorizarPagamento(BigDecimal.ZERO));
        assertFalse(gateway.autorizarPagamento(new BigDecimal("5000.01")));
    }
}
