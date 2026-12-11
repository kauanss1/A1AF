package com.a1acarwash.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "ordem_servico")
public class OrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusOS status = StatusOS.AGUARDANDO;

    @Column(name = "valor_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    @Column(name = "desconto", nullable = false, precision = 12, scale = 2)
    private BigDecimal desconto = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Veiculo veiculo;

    @ManyToOne(fetch = FetchType.LAZY)
    private LavadorAtendente lavadorAtendente;

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemServico> itensServico = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "pagamento_id", unique = true)
    private Pagamento pagamento;

    @OneToOne(optional = false, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "agendamento_id", unique = true, nullable = false)
    private Agendamento agendamento;

    public BigDecimal calcularValorTotal() {
        BigDecimal subtotal = itensServico.stream()
                .map(ItemServico::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        valorTotal = subtotal.subtract(desconto == null ? BigDecimal.ZERO : desconto);
        return valorTotal;
    }

    public void atualizarStatus(StatusOS novoStatus) {
        if (novoStatus == null) {
            throw new IllegalArgumentException("Status obrigatorio.");
        }
        if (status == StatusOS.FINALIZADO && novoStatus != StatusOS.FINALIZADO) {
            throw new IllegalStateException("OS finalizada nao pode ser alterada.");
        }
        status = novoStatus;
    }

    public void cancelar() {
        if (status == StatusOS.FINALIZADO) {
            throw new IllegalStateException("OS finalizada nao pode ser cancelada.");
        }
        status = StatusOS.CANCELADO;
    }

    public void addItemServico(ItemServico item) {
        itensServico.add(item);
        item.setOrdemServico(this);
    }
}
