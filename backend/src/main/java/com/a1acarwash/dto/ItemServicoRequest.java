package com.a1acarwash.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemServicoRequest(
        @NotNull Long tipoServicoId,
        @NotNull @Positive Integer quantidade
) {
}
