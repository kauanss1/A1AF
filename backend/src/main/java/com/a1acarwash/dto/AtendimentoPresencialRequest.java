package com.a1acarwash.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record AtendimentoPresencialRequest(
        @NotNull Long clienteId,
        @NotNull Long veiculoId,
        @NotEmpty List<@NotNull Long> servicoIds
) {
}
