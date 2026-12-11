package com.a1acarwash.repository;

import com.a1acarwash.domain.Pessoa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.Collection;

public interface PessoaRepository extends JpaRepository<Pessoa, Long> {
    Optional<Pessoa> findByEmailIgnoreCase(String email);
    Optional<Pessoa> findByCpf(String cpf);
    boolean existsByCpfIn(Collection<String> cpfs);
}
