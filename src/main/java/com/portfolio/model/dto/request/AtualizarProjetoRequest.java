package com.portfolio.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AtualizarProjetoRequest(
        @NotBlank String nome,
        @NotNull LocalDate dataInicio,
        @NotNull LocalDate dataPrevisaoTermino,
        LocalDate dataTerminoReal,
        @NotNull @DecimalMin("0.01") BigDecimal orcamentoTotal,
        String descricao,
        @NotNull Long idMembroGerente
) {
}
