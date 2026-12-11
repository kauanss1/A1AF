package com.a1acarwash.repository;

import com.a1acarwash.domain.ExcecaoAgenda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExcecaoAgendaRepository extends JpaRepository<ExcecaoAgenda, Long> {
    Optional<ExcecaoAgenda> findByData(LocalDate data);
    List<ExcecaoAgenda> findByDataBetweenOrderByDataAsc(LocalDate inicio, LocalDate fim);
}
