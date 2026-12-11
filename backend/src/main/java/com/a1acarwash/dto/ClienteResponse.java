package com.a1acarwash.dto;

import java.time.LocalDate;

public record ClienteResponse(
        Long id,
        String nome,
        String cpf,
        String telefone,
        String email,
        LocalDate dataCadastro,
        boolean consentimentoLGPD
) {
}
