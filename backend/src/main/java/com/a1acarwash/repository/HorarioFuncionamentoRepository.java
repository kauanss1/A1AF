package com.a1acarwash.repository;

import com.a1acarwash.domain.HorarioFuncionamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;

public interface HorarioFuncionamentoRepository extends JpaRepository<HorarioFuncionamento, DayOfWeek> {
}
