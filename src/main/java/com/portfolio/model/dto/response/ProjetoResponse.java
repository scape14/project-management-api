package com.portfolio.model.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.portfolio.model.enumeracao.NivelRiscoEnum;
import com.portfolio.model.enumeracao.StatusProjetoEnum;

public record ProjetoResponse(
        Long id,
        String nome,
        LocalDate dataInicio,
        LocalDate dataPrevisaoTermino,
        LocalDate dataTerminoReal,
        BigDecimal orcamentoTotal,
        String descricao,
        Long idMembroGerente,
        StatusProjetoEnum status,
        NivelRiscoEnum nivelRisco,
        List<Long> idsMembros
) {
}
