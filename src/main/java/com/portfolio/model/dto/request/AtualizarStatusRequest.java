package com.portfolio.model.dto.request;

import com.portfolio.model.enumeracao.StatusProjetoEnum;

import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(@NotNull StatusProjetoEnum status) {
}
