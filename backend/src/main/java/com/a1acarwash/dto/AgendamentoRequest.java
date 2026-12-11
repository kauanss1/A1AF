package com.a1acarwash.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AgendamentoRequest(
        @NotNull Long ordemServicoId,
        @NotNull LocalDateTime dataHora,
        Long lavadorAtendenteId
) {
}
