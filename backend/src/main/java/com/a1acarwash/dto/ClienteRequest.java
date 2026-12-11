package com.a1acarwash.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank(message = "informe o nome") String nome,
        @NotBlank(message = "informe o CPF") @Size(max = 14, message = "o CPF deve ter no maximo 14 caracteres") String cpf,
        @NotBlank(message = "informe o telefone") String telefone,
        @NotBlank(message = "informe o e-mail") @Email(message = "informe um e-mail valido") String email,
        @NotBlank(message = "informe a senha") @Size(min = 8, message = "a senha deve ter pelo menos 8 caracteres") String senha,
        @NotNull(message = "e necessario aceitar o tratamento de dados") Boolean consentimentoLGPD
) {
}
