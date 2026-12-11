package com.a1acarwash.config;

import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.PerfilUsuario;
import com.a1acarwash.domain.Pessoa;
import com.a1acarwash.repository.PessoaRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PessoaUserDetailsServiceTest {

    @Test
    void authorityComesFromEntityTypeNotStoredProfile() {
        PessoaRepository repository = mock(PessoaRepository.class);
        Cliente cliente = new Cliente();
        cliente.setEmail("cliente@example.com");
        cliente.setSenha("hash");
        cliente.setPerfil(PerfilUsuario.GERENTE);
        when(repository.findByEmailIgnoreCase("cliente@example.com"))
                .thenReturn(Optional.of(cliente));

        var details = new PessoaUserDetailsService(repository, new PerfilUsuarioResolver())
                .loadUserByUsername("cliente@example.com");

        assertEquals("ROLE_CLIENTE",
                details.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void desconhecidoRecebeListaDeAuthoritiesVazia() {
        PessoaRepository repository = mock(PessoaRepository.class);
        Pessoa pessoa = new PessoaDesconhecida();
        pessoa.setEmail("desconhecido@example.com");
        pessoa.setSenha("hash");
        when(repository.findByEmailIgnoreCase("desconhecido@example.com"))
                .thenReturn(Optional.of(pessoa));

        var details = new PessoaUserDetailsService(repository, new PerfilUsuarioResolver())
                .loadUserByUsername("desconhecido@example.com");

        assertTrue(details.getAuthorities().isEmpty());
    }

    private static class PessoaDesconhecida extends Pessoa {
    }
}
