package com.a1acarwash.service;

import java.math.BigDecimal;

public interface OperadoraCartaoGateway {
    boolean autorizarPagamento(BigDecimal valor);
}
