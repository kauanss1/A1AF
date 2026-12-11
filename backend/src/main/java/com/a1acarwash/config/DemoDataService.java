package com.a1acarwash.config;

import com.a1acarwash.domain.Agendamento;
import com.a1acarwash.domain.AgendamentoItemServico;
import com.a1acarwash.domain.CategoriaServico;
import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.FormaPagamento;
import com.a1acarwash.domain.Gerente;
import com.a1acarwash.domain.HorarioFuncionamento;
import com.a1acarwash.domain.ItemServico;
import com.a1acarwash.domain.LavadorAtendente;
import com.a1acarwash.domain.OperadoraCartao;
import com.a1acarwash.domain.OrdemServico;
import com.a1acarwash.domain.Pagamento;
import com.a1acarwash.domain.PerfilUsuario;
import com.a1acarwash.domain.StatusAgendamento;
import com.a1acarwash.domain.StatusFuncionario;
import com.a1acarwash.domain.StatusOS;
import com.a1acarwash.domain.StatusPagamento;
import com.a1acarwash.domain.TipoServico;
import com.a1acarwash.domain.Veiculo;
import com.a1acarwash.repository.AgendamentoRepository;
import com.a1acarwash.repository.ClienteRepository;
import com.a1acarwash.repository.GerenteRepository;
import com.a1acarwash.repository.HorarioFuncionamentoRepository;
import com.a1acarwash.repository.LavadorAtendenteRepository;
import com.a1acarwash.repository.OperadoraCartaoRepository;
import com.a1acarwash.repository.OrdemServicoRepository;
import com.a1acarwash.repository.TipoServicoRepository;
import com.a1acarwash.repository.VeiculoRepository;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Service
@Order(2)
public class DemoDataService implements ApplicationRunner {

    private final ClienteRepository clienteRepository;
    private final GerenteRepository gerenteRepository;
    private final HorarioFuncionamentoRepository horarioRepository;
    private final LavadorAtendenteRepository lavadorRepository;
    private final VeiculoRepository veiculoRepository;
    private final TipoServicoRepository tipoServicoRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final OperadoraCartaoRepository operadoraRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final EntityManager entityManager;
    private final boolean enabled;
    private final String gerenteEmail;
    private final String gerenteSenha;

    public DemoDataService(
            ClienteRepository clienteRepository,
            GerenteRepository gerenteRepository,
            HorarioFuncionamentoRepository horarioRepository,
            LavadorAtendenteRepository lavadorRepository,
            VeiculoRepository veiculoRepository,
            TipoServicoRepository tipoServicoRepository,
            AgendamentoRepository agendamentoRepository,
            OrdemServicoRepository ordemServicoRepository,
            OperadoraCartaoRepository operadoraRepository,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate,
            EntityManager entityManager,
            @Value("${app.seed.demo-data:true}") boolean enabled,
            @Value("${app.seed.gerente-email}") String gerenteEmail,
            @Value("${app.seed.gerente-senha}") String gerenteSenha
    ) {
        this.clienteRepository = clienteRepository;
        this.gerenteRepository = gerenteRepository;
        this.horarioRepository = horarioRepository;
        this.lavadorRepository = lavadorRepository;
        this.veiculoRepository = veiculoRepository;
        this.tipoServicoRepository = tipoServicoRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.ordemServicoRepository = ordemServicoRepository;
        this.operadoraRepository = operadoraRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.entityManager = entityManager;
        this.enabled = enabled;
        this.gerenteEmail = gerenteEmail;
        this.gerenteSenha = gerenteSenha;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (enabled) {
            if (clienteRepository.count() == 0) {
                seedDemoData();
            }
            inicializarHorarioSemanal();
            atualizarNomesFuncionariosBase();
        }
    }

    @Transactional
    public void resetDemoData() {
        if (!enabled) {
            throw new IllegalStateException("A redefinicao dos dados de demonstracao esta desabilitada.");
        }
        List.of(
                "item_servico",
                "agendamento_item_servico",
                "ordem_servico",
                "pagamento",
                "agendamento",
                "excecao_agenda",
                "horario_funcionamento",
                "veiculo",
                "lavador_atendente",
                "gerente",
                "funcionario",
                "cliente",
                "pessoa",
                "tipo_servico",
                "operadora_cartao"
        ).forEach(table -> jdbcTemplate.execute("DELETE FROM " + table));
        entityManager.clear();
        seedDemoData();
        inicializarHorarioSemanal();
    }

    private void inicializarHorarioSemanal() {
        for (DayOfWeek dia : DayOfWeek.values()) {
            if (horarioRepository.existsById(dia)) {
                continue;
            }
            HorarioFuncionamento horario = new HorarioFuncionamento();
            horario.setDiaSemana(dia);
            boolean aberto = dia != DayOfWeek.SUNDAY;
            horario.setAberto(aberto);
            horario.setHoraAbertura(aberto ? LocalTime.of(8, 0) : null);
            horario.setHoraFechamento(aberto ? LocalTime.of(18, 0) : null);
            horarioRepository.save(horario);
        }
    }

    private void atualizarNomesFuncionariosBase() {
        atualizarNomeFuncionario("carlos@a1acarwash.com.br", "Kauan Silva");
        atualizarNomeFuncionario("joao@a1acarwash.com.br", "Gustavo Solis");
        atualizarNomeFuncionario("mariana@a1acarwash.com.br", "Pedro Alves");
    }

    private void atualizarNomeFuncionario(String email, String nome) {
        lavadorRepository.findByEmailIgnoreCase(email).ifPresent(funcionario -> {
            funcionario.setNome(nome);
            lavadorRepository.save(funcionario);
        });
    }

    private void seedDemoData() {
        Gerente gerente = gerenteRepository.findByEmailIgnoreCase(gerenteEmail).orElseGet(() -> {
            Gerente novo = new Gerente();
            novo.setNome("Gerente Administrativo");
            novo.setCpf("000.000.000-00");
            novo.setTelefone("(34) 90000-0000");
            novo.setEmail(gerenteEmail);
            novo.setSenha(passwordEncoder.encode(gerenteSenha));
            novo.setPerfil(PerfilUsuario.GERENTE);
            novo.setAtivo(true);
            novo.setSalario(BigDecimal.ZERO);
            novo.setDataAdmissao(LocalDate.now());
            novo.setMatricula("ADM-001");
            return gerenteRepository.save(novo);
        });

        List<Cliente> clientes = List.of(
                criarCliente("Marcos Oliveira", "123.456.789-09", "marcos@a1acarwash.com.br", "34900000001"),
                criarCliente("Ana Beatriz Costa", "987.654.321-00", "ana@a1acarwash.com.br", "34900000002"),
                criarCliente("Rafael Mendes", "456.789.123-45", "rafael@a1acarwash.com.br", "34900000003")
        );
        clientes = clienteRepository.saveAll(clientes);

        List<LavadorAtendente> funcionarios = List.of(
                criarFuncionario("Kauan Silva", "111.111.111-11", "carlos@a1acarwash.com.br", "34900000101", "Lavagem completa", gerente),
                criarFuncionario("Gustavo Solis", "222.222.222-22", "joao@a1acarwash.com.br", "34900000102", "Polimento e cera", gerente),
                criarFuncionario("Pedro Alves", "333.333.333-33", "mariana@a1acarwash.com.br", "34900000103", "Atendimento", gerente)
        );
        lavadorRepository.saveAll(funcionarios);

        List<Veiculo> veiculos = veiculoRepository.saveAll(List.of(
                criarVeiculo("ABC-1D23", "Onix", "Prata", clientes.get(0)),
                criarVeiculo("RTY-7U89", "HB20", "Vermelha", clientes.get(1)),
                criarVeiculo("FGH-2J34", "Civic", "Preta", clientes.get(2))
        ));

        List<TipoServico> servicos = tipoServicoRepository.saveAll(List.of(
                criarServico("Lavagem simples", "40.00", 30, CategoriaServico.LAVAGEM_SIMPLES),
                criarServico("Lavagem completa", "80.00", 60, CategoriaServico.LAVAGEM_COMPLETA),
                criarServico("Cera protetora", "50.00", 40, CategoriaServico.CERA),
                criarServico("Higienização interna", "120.00", 90, CategoriaServico.HIGIENIZACAO)
        ));

        OperadoraCartao operadora = new OperadoraCartao();
        operadora.setNome("Operadora Demo");
        operadora.setBandeira("VISA");
        operadoraRepository.save(operadora);

        criarHistorico(clientes.get(0), veiculos.get(0), servicos.get(0), FormaPagamento.PIX, 4);
        criarHistorico(clientes.get(1), veiculos.get(1), servicos.get(1), FormaPagamento.CARTAO_CREDITO, 2);
    }

    private Cliente criarCliente(String nome, String cpf, String email, String telefone) {
        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setCpf(cpf);
        cliente.setTelefone(telefone);
        cliente.setEmail(email);
        cliente.setSenha(passwordEncoder.encode("senha123"));
        cliente.setPerfil(PerfilUsuario.CLIENTE);
        cliente.setAtivo(true);
        cliente.setDataCadastro(LocalDate.now().minusMonths(2));
        cliente.setConsentimentoLGPD(true);
        return cliente;
    }

    private LavadorAtendente criarFuncionario(
            String nome,
            String cpf,
            String email,
            String telefone,
            String especialidade,
            Gerente gerente
    ) {
        LavadorAtendente funcionario = new LavadorAtendente();
        funcionario.setNome(nome);
        funcionario.setCpf(cpf);
        funcionario.setTelefone(telefone);
        funcionario.setEmail(email);
        funcionario.setSenha(passwordEncoder.encode("senha123"));
        funcionario.setPerfil(PerfilUsuario.ATENDENTE_LAVADOR);
        funcionario.setAtivo(true);
        funcionario.setSalario(new BigDecimal("2200.00"));
        funcionario.setDataAdmissao(LocalDate.now().minusMonths(3));
        funcionario.setEspecialidade(especialidade);
        funcionario.setStatus(StatusFuncionario.DISPONIVEL);
        funcionario.setGerente(gerente);
        return funcionario;
    }

    private Veiculo criarVeiculo(String placa, String modelo, String cor, Cliente cliente) {
        Veiculo veiculo = new Veiculo();
        veiculo.setPlaca(placa);
        veiculo.setModelo(modelo);
        veiculo.setCor(cor);
        veiculo.setCliente(cliente);
        return veiculo;
    }

    private TipoServico criarServico(String descricao, String preco, int duracao, CategoriaServico categoria) {
        TipoServico servico = new TipoServico();
        servico.setDescricao(descricao);
        servico.setPrecoBase(new BigDecimal(preco));
        servico.setDuracaoMin(duracao);
        servico.setCategoria(categoria);
        servico.setAtivo(true);
        return servico;
    }

    private void criarHistorico(
            Cliente cliente,
            Veiculo veiculo,
            TipoServico servico,
            FormaPagamento forma,
            int diasAtras
    ) {
        LocalDateTime data = LocalDateTime.now().minusDays(diasAtras);
        Agendamento agendamento = new Agendamento();
        agendamento.setCliente(cliente);
        agendamento.setVeiculo(veiculo);
        agendamento.setDataHora(data);
        agendamento.setStatus(StatusAgendamento.FINALIZADO);
        AgendamentoItemServico reservado = new AgendamentoItemServico();
        reservado.setTipoServico(servico);
        reservado.setQuantidade(1);
        reservado.setPrecoUnitario(servico.getPrecoBase());
        agendamento.addItemServico(reservado);
        agendamentoRepository.save(agendamento);

        OrdemServico ordem = new OrdemServico();
        ordem.setCliente(cliente);
        ordem.setVeiculo(veiculo);
        ordem.setAgendamento(agendamento);
        ordem.setDataHora(data);
        ordem.setStatus(StatusOS.FINALIZADO);
        ItemServico item = new ItemServico();
        item.setTipoServico(servico);
        item.setQuantidade(1);
        item.setPrecoUnitario(servico.getPrecoBase());
        ordem.addItemServico(item);
        ordem.calcularValorTotal();

        Pagamento pagamento = new Pagamento();
        pagamento.setValor(servico.getPrecoBase());
        pagamento.setFormaPagamento(forma);
        pagamento.setStatus(StatusPagamento.APROVADO);
        pagamento.setDataPagamento(data);
        ordem.setPagamento(pagamento);
        ordemServicoRepository.save(ordem);
    }
}
