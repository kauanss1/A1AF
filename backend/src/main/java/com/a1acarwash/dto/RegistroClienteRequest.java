package com.a1acarwash.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistroClienteRequest(
        @NotBlank(message = "Informe o nome.") String nome,
        @NotBlank(message = "Informe o CPF.")
        @Size(max = 14, message = "O CPF deve ter no maximo 14 caracteres.") String cpf,
        @NotBlank(message = "Informe o telefone.") String telefone,
        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "Informe um e-mail valido.") String email,
        @NotBlank(message = "Informe a senha.")
        @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres.") String senha,
        @NotBlank(message = "Confirme a senha.") String confirmarSenha,
        @NotNull(message = "O consentimento LGPD e obrigatorio.")
        @AssertTrue(message = "E necessario aceitar o tratamento de dados.")
        Boolean consentimentoLGPD
) {
}
