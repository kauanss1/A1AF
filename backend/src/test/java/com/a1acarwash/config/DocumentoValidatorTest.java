package com.a1acarwash.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DocumentoValidatorTest {

    private final DocumentoValidator validator = new DocumentoValidator();

    @Test
    void aceitaCpfComOnzeDigitosMesmoSemDigitosVerificadoresValidos() {
        assertDoesNotThrow(() -> validator.validarCpf("456.789.123-55"));
    }

    @Test
    void rejeitaCpfComFormatoOuQuantidadeDeDigitosInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> validator.validarCpf("456.789.123"));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validarCpf("abc45678912355"));
    }

}
