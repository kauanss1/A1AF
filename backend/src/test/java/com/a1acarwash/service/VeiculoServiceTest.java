package com.a1acarwash.service;

import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.Veiculo;
import com.a1acarwash.dto.VeiculoRequest;
import com.a1acarwash.repository.AgendamentoRepository;
import com.a1acarwash.repository.ClienteRepository;
import com.a1acarwash.repository.OrdemServicoRepository;
import com.a1acarwash.repository.VeiculoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VeiculoServiceTest {

    private VeiculoRepository veiculoRepository;
    private ClienteRepository clienteRepository;
    private VeiculoService service;

    @BeforeEach
    void setUp() {
        veiculoRepository = mock(VeiculoRepository.class);
        clienteRepository = mock(ClienteRepository.class);
        service = new VeiculoService(
                veiculoRepository,
                clienteRepository,
                mock(AgendamentoRepository.class),
                mock(OrdemServicoRepository.class)
        );
    }

    @Test
    void cadastraPlacaSemValidarFormato() {
        Cliente cliente = new Cliente();
        cliente.setId(7L);
        when(clienteRepository.findById(7L)).thenReturn(Optional.of(cliente));
        when(veiculoRepository.findByPlacaIgnoreCase("12ABC34")).thenReturn(Optional.empty());
        when(veiculoRepository.save(any(Veiculo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.cadastrar(new VeiculoRequest("12ABC34", "Modelo", "Preto", 7L));

        assertEquals("12ABC34", response.placa());
    }
}
