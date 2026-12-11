package com.a1acarwash.dto;

import com.a1acarwash.domain.FormaPagamento;
import jakarta.validation.constraints.NotNull;

public record PagamentoRequest(
        @NotNull FormaPagamento formaPagamento,
        Boolean simularCartaoAprovado
) {
}
