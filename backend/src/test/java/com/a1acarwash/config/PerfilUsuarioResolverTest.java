package com.a1acarwash.config;

import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.Gerente;
import com.a1acarwash.domain.LavadorAtendente;
import com.a1acarwash.domain.PerfilUsuario;
import com.a1acarwash.domain.Pessoa;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PerfilUsuarioResolverTest {

    private final PerfilUsuarioResolver resolver = new PerfilUsuarioResolver();

    @Test
    void resolvePapeisPelosTiposConcretos() {
        assertEquals(PerfilUsuario.CLIENTE, resolver.resolver(new Cliente()).orElseThrow());
        assertEquals(PerfilUsuario.GERENTE, resolver.resolver(new Gerente()).orElseThrow());
        assertEquals(PerfilUsuario.ATENDENTE_LAVADOR,
                resolver.resolver(new LavadorAtendente()).orElseThrow());
    }

    @Test
    void tipoDesconhecidoNaoRecebePapel() {
        assertTrue(resolver.resolver(new PessoaDesconhecida()).isEmpty());
    }

    private static class PessoaDesconhecida extends Pessoa {
    }
}
