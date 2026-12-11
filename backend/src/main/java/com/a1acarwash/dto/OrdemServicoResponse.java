package com.a1acarwash.dto;

import com.a1acarwash.domain.StatusOS;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrdemServicoResponse(
        Long id,
        LocalDateTime dataHora,
        StatusOS status,
        BigDecimal valorTotal,
        BigDecimal desconto,
        Integer duracaoMin,
        Long clienteId,
        Long veiculoId,
        Long lavadorAtendenteId,
        String clienteNome,
        String veiculoDescricao,
        List<String> servicos
) {
}
