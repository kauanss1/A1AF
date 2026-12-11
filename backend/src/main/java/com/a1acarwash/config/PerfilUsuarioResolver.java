package com.a1acarwash.config;

import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.Gerente;
import com.a1acarwash.domain.LavadorAtendente;
import com.a1acarwash.domain.Pessoa;
import com.a1acarwash.domain.PerfilUsuario;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PerfilUsuarioResolver {

    public Optional<PerfilUsuario> resolver(Pessoa pessoa) {
        if (pessoa == null) {
            return Optional.empty();
        }
        Object entidade = Hibernate.unproxy(pessoa);
        if (entidade instanceof Cliente) {
            return Optional.of(PerfilUsuario.CLIENTE);
        }
        if (entidade instanceof Gerente) {
            return Optional.of(PerfilUsuario.GERENTE);
        }
        if (entidade instanceof LavadorAtendente) {
            return Optional.of(PerfilUsuario.ATENDENTE_LAVADOR);
        }
        return Optional.empty();
    }
}
