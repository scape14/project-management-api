package com.portfolio.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ProjetoRequest(
        @NotBlank String nome,
        @NotNull LocalDate dataInicio,
        @NotNull LocalDate dataPrevisaoTermino,
        LocalDate dataTerminoReal,
        @NotNull @DecimalMin("0.01") BigDecimal orcamentoTotal,
        String descricao,
        @NotNull Long idMembroGerente,
        @Size(min = 1, max = 10) List<Long> idsMembros
) {
}
