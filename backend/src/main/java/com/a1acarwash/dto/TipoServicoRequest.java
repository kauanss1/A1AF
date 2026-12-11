package com.a1acarwash.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import com.a1acarwash.domain.CategoriaServico;

import java.math.BigDecimal;

public record TipoServicoRequest(
        @NotBlank String descricao,
        @NotNull @Positive BigDecimal precoBase,
        @NotNull @Positive Integer duracaoMin,
        @NotNull CategoriaServico categoria
) {
}
