package com.a1acarwash.dto;

import jakarta.validation.constraints.NotBlank;

public record MeuVeiculoRequest(
        @NotBlank String placa,
        @NotBlank String modelo,
        @NotBlank String cor
) {
}
