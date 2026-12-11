package com.a1acarwash.dto;

import java.math.BigDecimal;
import com.a1acarwash.domain.CategoriaServico;

public record TipoServicoResponse(
        Long id,
        String descricao,
        BigDecimal precoBase,
        Integer duracaoMin,
        CategoriaServico categoria,
        boolean ativo
) {
}
