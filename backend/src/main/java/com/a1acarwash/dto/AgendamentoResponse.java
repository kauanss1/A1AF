package com.a1acarwash.dto;

import com.a1acarwash.domain.StatusAgendamento;

import java.time.LocalDateTime;
import java.util.List;

public record AgendamentoResponse(
        Long id,
        LocalDateTime dataHora,
        StatusAgendamento status,
        Long ordemServicoId,
        Long lavadorAtendenteId,
        Long clienteId,
        String clienteNome,
        Long veiculoId,
        String veiculoDescricao,
        List<String> servicos
) {
}
