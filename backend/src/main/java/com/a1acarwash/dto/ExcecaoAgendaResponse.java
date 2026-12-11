package com.a1acarwash.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ExcecaoAgendaResponse(
        Long id,
        LocalDate data,
        String descricao,
        boolean fechado,
        LocalTime horaAbertura,
        LocalTime horaFechamento
) {
}
