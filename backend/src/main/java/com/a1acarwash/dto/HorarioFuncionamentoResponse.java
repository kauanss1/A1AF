package com.a1acarwash.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record HorarioFuncionamentoResponse(
        DayOfWeek diaSemana,
        boolean aberto,
        LocalTime horaAbertura,
        LocalTime horaFechamento
) {
}
