package com.a1acarwash.dto;

import com.a1acarwash.domain.StatusFuncionario;

import java.math.BigDecimal;

public record LavadorAtendenteResponse(
        Long id,
        String nome,
        String cpf,
        String telefone,
        String email,
        BigDecimal salario,
        String especialidade,
        StatusFuncionario status,
        boolean ativo
) {
}
