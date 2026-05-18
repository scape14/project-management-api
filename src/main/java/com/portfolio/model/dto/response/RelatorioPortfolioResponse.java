package com.portfolio.model.dto.response;

import java.math.BigDecimal;
import java.util.Map;

import com.portfolio.model.enumeracao.StatusProjetoEnum;

public record RelatorioPortfolioResponse(
        Map<StatusProjetoEnum, Long> quantidadePorStatus,
        Map<StatusProjetoEnum, BigDecimal> orcamentoTotalPorStatus,
        Double mediaDuracaoProjetosEncerradosDias,
        Long totalMembrosUnicosAlocados
) {
}
