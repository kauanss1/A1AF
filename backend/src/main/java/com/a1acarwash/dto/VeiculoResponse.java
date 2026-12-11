package com.a1acarwash.dto;

public record VeiculoResponse(
        Long id,
        String placa,
        String modelo,
        String cor,
        Long clienteId
) {
}
