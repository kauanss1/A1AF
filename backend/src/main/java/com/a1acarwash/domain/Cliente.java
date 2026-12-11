package com.a1acarwash.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "id")
public class Cliente extends Pessoa {

    @Column(name = "data_cadastro", nullable = false)
    private LocalDate dataCadastro;

    @Column(name = "consentimento_lgpd", nullable = false)
    private boolean consentimentoLGPD;

    @OneToMany(mappedBy = "cliente", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Veiculo> veiculos = new ArrayList<>();

    @OneToMany(mappedBy = "cliente")
    private List<OrdemServico> ordensServico = new ArrayList<>();

    public void cadastrar() {
        if (dataCadastro == null) {
            dataCadastro = LocalDate.now();
        }
    }

    public List<OrdemServico> consultarHistorico() {
        return List.copyOf(ordensServico);
    }

    /**
     * Retorna o status atual de uma OS do cliente.
     */
    public StatusOS consultarStatusOS(OrdemServico os) {
        if (os == null) {
            throw new IllegalArgumentException("Ordem de servico obrigatoria.");
        }
        return os.getStatus();
    }

    /**
     * Cria e retorna um novo Agendamento para este cliente com status AGENDADO.
     * A validacao de horario e a persistencia sao responsabilidade do servico.
     */
    public Agendamento solicitarAgendamento(LocalDateTime dataHora) {
        if (dataHora == null) {
            throw new IllegalArgumentException("Data e hora do agendamento obrigatorias.");
        }
        Agendamento agendamento = new Agendamento();
        agendamento.setCliente(this);
        agendamento.setDataHora(dataHora);
        agendamento.setStatus(StatusAgendamento.AGENDADO);
        return agendamento;
    }
}
