package com.portfolio.model.dto.request;

import jakarta.validation.constraints.NotNull;

public record AlocacaoRequest(@NotNull Long idMembro) {
}
