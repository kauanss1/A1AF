package com.a1acarwash.dto;

import com.a1acarwash.domain.FormaPagamento;
import com.a1acarwash.domain.StatusPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        Long id,
        BigDecimal valor,
        FormaPagamento formaPagamento,
        StatusPagamento status,
        LocalDateTime dataPagamento,
        Long ordemServicoId
) {
}
