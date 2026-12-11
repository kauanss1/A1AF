package com.a1acarwash.config;

import com.a1acarwash.domain.Pessoa;
import com.a1acarwash.domain.PerfilUsuario;
import com.a1acarwash.repository.PessoaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CurrentUserService {

    private final PessoaRepository pessoaRepository;

    public CurrentUserService(PessoaRepository pessoaRepository) {
        this.pessoaRepository = pessoaRepository;
    }

    public Pessoa get(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario nao autenticado.");
        }
        return pessoaRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario nao encontrado."));
    }

    public Long getId(Authentication authentication) {
        return get(authentication).getId();
    }

    public void exigirDonoOuEquipe(Authentication authentication, Long clienteId) {
        Pessoa pessoa = get(authentication);
        if (pessoa.getPerfil() == PerfilUsuario.CLIENTE
                && !pessoa.getId().equals(clienteId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso permitido somente aos proprios dados.");
        }
    }
}
