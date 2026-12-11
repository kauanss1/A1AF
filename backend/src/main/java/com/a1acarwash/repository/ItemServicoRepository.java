package com.a1acarwash.repository;

import com.a1acarwash.domain.ItemServico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemServicoRepository extends JpaRepository<ItemServico, Long> {
    boolean existsByTipoServicoId(Long tipoServicoId);
}
