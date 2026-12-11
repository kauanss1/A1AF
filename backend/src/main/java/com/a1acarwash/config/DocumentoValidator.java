package com.a1acarwash.config;

import org.springframework.stereotype.Component;

@Component
public class DocumentoValidator {

    public void validarCpf(String cpf) {
        if (cpf == null) {
            throw new IllegalArgumentException("CPF obrigatorio.");
        }
        String valor = cpf.trim();
        if (!valor.matches("\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}")) {
            throw new IllegalArgumentException("Informe um CPF com 11 digitos.");
        }
    }

}
