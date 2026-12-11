package com.a1acarwash.dto;

import com.a1acarwash.domain.StatusFuncionario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LavadorAtendenteRequest(
        @NotBlank String nome,
        @NotBlank @Size(max = 14) String cpf,
        @NotBlank String telefone,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String senha,
        @NotNull BigDecimal salario,
        @NotNull LocalDate dataAdmissao,
        @NotBlank String especialidade,
        @NotNull StatusFuncionario status
) {
}
