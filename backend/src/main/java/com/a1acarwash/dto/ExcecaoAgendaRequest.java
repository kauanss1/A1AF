package com.a1acarwash.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record ExcecaoAgendaRequest(
        @NotNull @FutureOrPresent LocalDate data,
        @NotBlank @Size(max = 160) String descricao,
        boolean fechado,
        LocalTime horaAbertura,
        LocalTime horaFechamento
) {
}
