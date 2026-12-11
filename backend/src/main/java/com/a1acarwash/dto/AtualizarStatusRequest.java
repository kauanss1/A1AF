package com.a1acarwash.dto;

import com.a1acarwash.domain.StatusOS;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(
        @NotNull StatusOS status,
        Long lavadorAtendenteId
) {
}
