package com.a1acarwash.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
@Entity
@Table(name = "gerente")
@PrimaryKeyJoinColumn(name = "id")
public class Gerente extends Funcionario {

    @Column(nullable = false, unique = true)
    private String matricula;

    @Override
    public BigDecimal calcularComissao() {
        return getSalario();
    }

    /**
     * Cria e retorna um novo LavadorAtendente vinculado a este gerente.
     * A persistencia e responsabilidade do servico.
     */
    public LavadorAtendente cadastrarFuncionario() {
        LavadorAtendente novo = new LavadorAtendente();
        novo.setGerente(this);
        novo.setAtivo(true);
        novo.setStatus(StatusFuncionario.DISPONIVEL);
        novo.setPerfil(PerfilUsuario.ATENDENTE_LAVADOR);
        return novo;
    }

    /**
     * Vincula o lavador a este gerente e retorna o objeto atualizado.
     */
    public LavadorAtendente editarFuncionario(LavadorAtendente lavadorAtendente) {
        if (lavadorAtendente == null) {
            throw new IllegalArgumentException("Funcionario obrigatorio.");
        }
        lavadorAtendente.setGerente(this);
        return lavadorAtendente;
    }

    /**
     * Desativa o lavador/atendente, tornando-o indisponivel para novas OS.
     */
    public void desativarFuncionario(LavadorAtendente lavadorAtendente) {
        if (lavadorAtendente == null) {
            throw new IllegalArgumentException("Funcionario obrigatorio.");
        }
        lavadorAtendente.setStatus(StatusFuncionario.INATIVO);
        lavadorAtendente.setAtivo(false);
    }

    /**
     * Retorna resumo de relatorios operacionais do gerente.
     */
    public Object gerarRelatorios() {
        return Map.of(
                "gerente", getNome(),
                "matricula", matricula,
                "info", "Consulte os endpoints /relatorios para dados completos."
        );
    }

    /**
     * Inicializa e valida um novo tipo de servico para cadastro.
     */
    public void cadastrarTipoServico(TipoServico tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo de servico obrigatorio.");
        }
        tipo.cadastrar();
    }
}
