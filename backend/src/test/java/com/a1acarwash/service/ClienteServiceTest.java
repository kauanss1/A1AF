package com.a1acarwash.service;

import com.a1acarwash.config.DocumentoValidator;
import com.a1acarwash.domain.Cliente;
import com.a1acarwash.repository.ClienteRepository;
import com.a1acarwash.repository.PessoaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ClienteServiceTest {

    private ClienteRepository clienteRepository;
    private ClienteService service;

    @BeforeEach
    void setUp() {
        clienteRepository = mock(ClienteRepository.class);
        service = new ClienteService(
                clienteRepository,
                mock(PessoaRepository.class),
                mock(PasswordEncoder.class),
                mock(DocumentoValidator.class)
        );
    }

    @Test
    void listaClientesPaginadaComCpfMascarado() {
        var pageable = PageRequest.of(0, 10);
        Cliente cliente = new Cliente();
        cliente.setId(101L);
        cliente.setNome("Ana Souza");
        cliente.setCpf("12345678901");
        cliente.setTelefone("(34) 99999-0000");
        cliente.setEmail("ana@example.com");
        cliente.setDataCadastro(LocalDate.of(2026, 1, 2));
        when(clienteRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(cliente), pageable, 1));

        var pagina = service.listar(pageable);

        assertEquals(1, pagina.getTotalElements());
        assertEquals("Ana Souza", pagina.getContent().get(0).nome());
        assertEquals("***.456.789-**", pagina.getContent().get(0).cpf());
    }
}
