package com.a1acarwash.config;

import com.a1acarwash.domain.Pessoa;
import com.a1acarwash.repository.PessoaRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PessoaUserDetailsService implements UserDetailsService {

    private final PessoaRepository pessoaRepository;
    private final PerfilUsuarioResolver perfilUsuarioResolver;

    public PessoaUserDetailsService(PessoaRepository pessoaRepository,
                                   PerfilUsuarioResolver perfilUsuarioResolver) {
        this.pessoaRepository = pessoaRepository;
        this.perfilUsuarioResolver = perfilUsuarioResolver;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Pessoa pessoa = pessoaRepository.findByEmailIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado."));

        var usuario = User.withUsername(pessoa.getEmail())
                .password(pessoa.getSenha())
                .disabled(!pessoa.isAtivo());
        return perfilUsuarioResolver.resolver(pessoa)
                .map(perfil -> usuario.roles(perfil.name()).build())
                .orElseGet(() -> usuario.authorities(List.of()).build());
    }
}
