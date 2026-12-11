package com.a1acarwash.dto;

import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record HorarioFuncionamentoRequest(
        @NotNull DayOfWeek diaSemana,
        boolean aberto,
        LocalTime horaAbertura,
        LocalTime horaFechamento
) {
}
