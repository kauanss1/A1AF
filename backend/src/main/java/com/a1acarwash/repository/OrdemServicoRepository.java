package com.a1acarwash.repository;

import com.a1acarwash.domain.OrdemServico;
import com.a1acarwash.domain.StatusOS;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {
    List<OrdemServico> findByStatus(StatusOS status);
    List<OrdemServico> findByVeiculoPlacaContainingIgnoreCase(String placa);
    List<OrdemServico> findByClienteCpf(String cpf);
    Optional<OrdemServico> findByPagamentoId(Long pagamentoId);
    Optional<OrdemServico> findByAgendamentoId(Long agendamentoId);
    List<OrdemServico> findByStatusAndDataHoraBetween(
            StatusOS status,
            LocalDateTime inicio,
            LocalDateTime fim
    );
    List<OrdemServico> findByStatusAndDataHoraLessThanEqual(
            StatusOS status,
            LocalDateTime fim
    );
    List<OrdemServico> findByClienteId(Long clienteId);
    List<OrdemServico> findByVeiculoId(Long veiculoId);
    boolean existsByVeiculoIdAndStatusIn(Long veiculoId, List<StatusOS> statuses);
    List<OrdemServico> findByStatusAndLavadorAtendenteIsNullOrderByDataHoraAsc(StatusOS status);
    List<OrdemServico> findByLavadorAtendenteIdAndStatusInOrderByDataHoraAsc(
            Long lavadorAtendenteId,
            List<StatusOS> statuses
    );
    java.util.Optional<OrdemServico> findFirstByStatusAndLavadorAtendenteIsNullOrderByDataHoraAsc(StatusOS status);
}
