package com.a1acarwash.repository;

import com.a1acarwash.domain.Agendamento;
import com.a1acarwash.domain.StatusAgendamento;
import com.a1acarwash.domain.StatusAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
    List<Agendamento> findByClienteIdOrderByDataHoraDesc(Long clienteId);
    boolean existsByVeiculoIdAndStatusIn(Long veiculoId, List<StatusAgendamento> statuses);
    List<Agendamento> findAllByOrderByDataHoraAsc();
    List<Agendamento> findByDataHoraGreaterThanEqualAndDataHoraLessThan(
            LocalDateTime inicio,
            LocalDateTime fim
    );
}
