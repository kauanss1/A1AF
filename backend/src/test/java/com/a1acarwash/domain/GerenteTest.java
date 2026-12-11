package com.a1acarwash.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GerenteTest {

    private Gerente criarGerente() {
        Gerente g = new Gerente();
        g.setMatricula("GER-001");
        g.setNome("Ana Gerente");
        return g;
    }

    @Test
    void cadastrarFuncionarioCriaLavadorVinculadoAoGerente() {
        Gerente gerente = criarGerente();

        LavadorAtendente novo = gerente.cadastrarFuncionario();

        assertNotNull(novo);
        assertEquals(gerente, novo.getGerente());
        assertTrue(novo.isAtivo());
        assertEquals(StatusFuncionario.DISPONIVEL, novo.getStatus());
        assertEquals(PerfilUsuario.ATENDENTE_LAVADOR, novo.getPerfil());
    }

    @Test
    void editarFuncionarioVinculaGerente() {
        Gerente gerente = criarGerente();
        LavadorAtendente lavador = new LavadorAtendente();

        LavadorAtendente editado = gerente.editarFuncionario(lavador);

        assertEquals(gerente, editado.getGerente());
    }

    @Test
    void editarFuncionarioNuloLancaExcecao() {
        Gerente gerente = criarGerente();

        assertThrows(IllegalArgumentException.class, () -> gerente.editarFuncionario(null));
    }

    @Test
    void desativarFuncionarioMarcaInativoEIndisponivel() {
        Gerente gerente = criarGerente();
        LavadorAtendente lavador = new LavadorAtendente();
        lavador.setAtivo(true);
        lavador.setStatus(StatusFuncionario.DISPONIVEL);

        gerente.desativarFuncionario(lavador);

        assertFalse(lavador.isAtivo());
        assertEquals(StatusFuncionario.INATIVO, lavador.getStatus());
    }

    @Test
    void desativarFuncionarioNuloLancaExcecao() {
        Gerente gerente = criarGerente();

        assertThrows(IllegalArgumentException.class, () -> gerente.desativarFuncionario(null));
    }

    @Test
    void gerarRelatoriosRetornaMapaNaoNulo() {
        Gerente gerente = criarGerente();

        Object relatorio = gerente.gerarRelatorios();

        assertNotNull(relatorio);
    }

    @Test
    void cadastrarTipoServicoNuloLancaExcecao() {
        Gerente gerente = criarGerente();

        assertThrows(IllegalArgumentException.class, () -> gerente.cadastrarTipoServico(null));
    }
}
