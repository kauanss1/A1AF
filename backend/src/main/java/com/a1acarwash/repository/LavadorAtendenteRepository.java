package com.a1acarwash.repository;

import com.a1acarwash.domain.LavadorAtendente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LavadorAtendenteRepository extends JpaRepository<LavadorAtendente, Long> {
    Optional<LavadorAtendente> findByEmailIgnoreCase(String email);
}
