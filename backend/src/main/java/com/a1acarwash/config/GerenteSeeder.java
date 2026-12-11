package com.a1acarwash.config;

import com.a1acarwash.domain.Gerente;
import com.a1acarwash.domain.PerfilUsuario;
import com.a1acarwash.repository.GerenteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Order(1)
public class GerenteSeeder implements ApplicationRunner {

    private final GerenteRepository gerenteRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String senha;

    public GerenteSeeder(
            GerenteRepository gerenteRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.gerente-email}") String email,
            @Value("${app.seed.gerente-senha}") String senha
    ) {
        this.gerenteRepository = gerenteRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (gerenteRepository.existsByEmailIgnoreCase(email)) {
            return;
        }

        Gerente gerente = new Gerente();
        gerente.setNome("Gerente Administrativo");
        gerente.setCpf("000.000.000-00");
        gerente.setTelefone("(00) 00000-0000");
        gerente.setEmail(email);
        gerente.setSenha(passwordEncoder.encode(senha));
        gerente.setPerfil(PerfilUsuario.GERENTE);
        gerente.setAtivo(true);
        gerente.setSalario(BigDecimal.ZERO);
        gerente.setDataAdmissao(LocalDate.now());
        gerente.setMatricula("ADM-001");
        gerenteRepository.save(gerente);
    }
}
