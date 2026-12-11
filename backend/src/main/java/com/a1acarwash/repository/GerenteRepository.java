package com.a1acarwash.repository;

import com.a1acarwash.domain.Gerente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GerenteRepository extends JpaRepository<Gerente, Long> {
    Optional<Gerente> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
