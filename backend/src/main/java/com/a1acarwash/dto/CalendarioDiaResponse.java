package com.a1acarwash.dto;

import java.time.LocalDate;

public record CalendarioDiaResponse(
        LocalDate data,
        boolean disponivel,
        String motivo
) {
}
