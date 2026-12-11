package com.a1acarwash.repository;

import com.a1acarwash.domain.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
    Optional<Veiculo> findByPlacaIgnoreCase(String placa);
    List<Veiculo> findByClienteId(Long clienteId);
    Optional<Veiculo> findByIdAndClienteId(Long id, Long clienteId);
}
