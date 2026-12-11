package com.a1acarwash.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record SolicitarAgendamentoRequest(
        @NotNull Long veiculoId,
        @NotEmpty List<@NotNull Long> servicoIds,
        @NotNull LocalDateTime dataHora,
        boolean modoDemo
) {
}
