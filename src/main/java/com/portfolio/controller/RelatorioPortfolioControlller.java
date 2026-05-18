package com.portfolio.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.portfolio.model.dto.response.RelatorioPortfolioResponse;
import com.portfolio.service.RelatorioPortfolioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/relatorios")
@RequiredArgsConstructor
@Tag(name = "Relatórios", description = "Endpoints para geração de relatórios do portfolio")
public class RelatorioPortfolioControlller {

    private final RelatorioPortfolioService relatorioPortfolioServico;

    @GetMapping("/portfolio")
    @Operation(summary = "Relatório resumido do portfolio", description = "Gera um relatório resumido com estatísticas do portfolio de projetos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Relatório gerado com sucesso")
    })
    public RelatorioPortfolioResponse resumoPortfolio() {
        return relatorioPortfolioServico.gerar();
    }
}
