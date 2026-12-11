package com.a1acarwash.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "lavador_atendente")
@PrimaryKeyJoinColumn(name = "id")
public class LavadorAtendente extends Funcionario {

    @Column(nullable = false)
    private String especialidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusFuncionario status = StatusFuncionario.DISPONIVEL;

    @ManyToOne(fetch = FetchType.LAZY)
    private Gerente gerente;

    @Override
    public BigDecimal calcularComissao() {
        return BigDecimal.ZERO;
    }

    public void atualizarStatusOS(OrdemServico os) {
        if (os == null) {
            throw new IllegalArgumentException("Ordem de servico obrigatoria.");
        }
    }

    public void executarServico(OrdemServico os) {
        if (status != StatusFuncionario.DISPONIVEL) {
            throw new IllegalStateException("Lavador nao esta disponivel.");
        }
        atualizarStatusOS(os);
    }

    /**
     * Conduz o registro do pagamento de uma OS pronta, conforme UC06 do Diagrama de Sequencia.
     * Valida a OS, processa o pagamento via dominio e retorna o comprovante textual.
     * A autorizacao por cartao e gerenciada pelo servico via gateway.
     *
     * @param os   Ordem de servico com status PRONTO
     * @param forma Forma de pagamento escolhida
     * @return String com o texto do comprovante se aprovado, vazio se nao aprovado
     */
    public String registrarPagamento(OrdemServico os, FormaPagamento forma) {
        if (os == null) {
            throw new IllegalArgumentException("Ordem de servico obrigatoria.");
        }
        if (os.getStatus() != StatusOS.PRONTO) {
            throw new IllegalStateException("OS deve estar com status PRONTO para registrar pagamento.");
        }
        os.calcularValorTotal();
        Pagamento pagamento = os.getPagamento();
        if (pagamento == null) {
            pagamento = new Pagamento();
            os.setPagamento(pagamento);
        }
        pagamento.setValor(os.getValorTotal());
        pagamento.setFormaPagamento(forma);
        pagamento.setStatus(StatusPagamento.PENDENTE);
        boolean aprovado = pagamento.processar();
        if (aprovado) {
            os.atualizarStatus(StatusOS.FINALIZADO);
            return pagamento.gerarRecibo();
        }
        return "";
    }

    /**
     * Retorna o historico de ordens de servico de um cliente.
     */
    public List<OrdemServico> consultarHistorico(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente obrigatorio.");
        }
        return cliente.consultarHistorico();
    }

    /**
     * Retorna o status atual de uma ordem de servico.
     */
    public StatusOS consultarStatusOS(OrdemServico os) {
        if (os == null) {
            throw new IllegalArgumentException("Ordem de servico obrigatoria.");
        }
        return os.getStatus();
    }
}
