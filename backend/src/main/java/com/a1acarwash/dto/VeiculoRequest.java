package com.a1acarwash.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VeiculoRequest(
        @NotBlank String placa,
        @NotBlank String modelo,
        @NotBlank String cor,
        @NotNull Long clienteId
) {
}
