package com.a1acarwash.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class MockOperadoraCartaoGateway implements OperadoraCartaoGateway {

    @Override
    public boolean autorizarPagamento(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return valor.compareTo(new BigDecimal("5000.00")) <= 0;
    }
}
