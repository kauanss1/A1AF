package com.a1acarwash.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "agendamento")
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusAgendamento status = StatusAgendamento.AGENDADO;

    @ManyToOne(fetch = FetchType.LAZY)
    private LavadorAtendente lavadorAtendente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "veiculo_id")
    private Veiculo veiculo;

    @OneToMany(mappedBy = "agendamento", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    private List<AgendamentoItemServico> itensServico = new ArrayList<>();

    public void confirmar() {
        if (dataHora == null) {
            throw new IllegalStateException("Agendamento sem data e hora.");
        }
        if (status != StatusAgendamento.AGENDADO) {
            throw new IllegalStateException("Somente agendamentos pendentes podem ser confirmados.");
        }
        status = StatusAgendamento.CONFIRMADO;
    }

    public void cancelar() {
        status = StatusAgendamento.CANCELADO;
    }

    public void finalizar() {
        if (status != StatusAgendamento.CONFIRMADO) {
            throw new IllegalStateException("Somente agendamentos confirmados podem ser finalizados.");
        }
        status = StatusAgendamento.FINALIZADO;
    }

    public void addItemServico(AgendamentoItemServico item) {
        itensServico.add(item);
        item.setAgendamento(this);
    }
}
