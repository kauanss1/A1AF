package com.a1acarwash.repository;

import com.a1acarwash.domain.AgendamentoItemServico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgendamentoItemServicoRepository extends JpaRepository<AgendamentoItemServico, Long> {
    boolean existsByTipoServicoId(Long tipoServicoId);
}
