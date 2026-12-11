package com.a1acarwash.config;

import com.a1acarwash.repository.PessoaRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(3)
public class DadosExemploSeeder implements ApplicationRunner {

    private final PessoaRepository pessoaRepository;
    private final PasswordEncoder passwordEncoder;

    public DadosExemploSeeder(PessoaRepository pessoaRepository, PasswordEncoder passwordEncoder) {
        this.pessoaRepository = pessoaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        pessoaRepository.findAll().stream()
                .filter(pessoa -> pessoa.getEmail().toLowerCase().endsWith("@a1acarwash.com.br")
                        && !pessoa.getEmail().equalsIgnoreCase("gerente@a1acarwash.com.br"))
                .forEach(pessoa -> pessoa.setSenha(passwordEncoder.encode("senha123")));
    }
}
