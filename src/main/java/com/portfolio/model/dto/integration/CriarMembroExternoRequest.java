package com.portfolio.model.dto.integration;

import jakarta.validation.constraints.NotBlank;

public record CriarMembroExternoRequest(
        @NotBlank String nome,
        @NotBlank String atribuicao
) {
}
