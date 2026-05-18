package com.portfolio.service;

import com.portfolio.model.entity.Projeto;
import com.portfolio.model.enumeracao.StatusProjetoEnum;
import com.portfolio.model.dto.response.RelatorioPortfolioResponse;
import com.portfolio.model.repository.ProjetoRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RelatorioPortfolioService {

    private final ProjetoRepository projetoRepositorio;

    @Transactional(readOnly = true)
    public RelatorioPortfolioResponse gerar() {
        List<Projeto> projetos = projetoRepositorio.findAll();

        Map<StatusProjetoEnum, Long> quantidadePorStatus = new EnumMap<>(StatusProjetoEnum.class);
        Map<StatusProjetoEnum, BigDecimal> orcamentoPorStatus = new EnumMap<>(StatusProjetoEnum.class);

        for (StatusProjetoEnum status : StatusProjetoEnum.values()) {
            quantidadePorStatus.put(status, 0L);
            orcamentoPorStatus.put(status, BigDecimal.ZERO);
        }

        double somaDuracao = 0;
        long quantidadeEncerrados = 0;

        for (Projeto projeto : projetos) {
            quantidadePorStatus.merge(projeto.getStatus(), 1L, Long::sum);
            orcamentoPorStatus.merge(projeto.getStatus(), projeto.getOrcamentoTotal(), BigDecimal::add);

            if (projeto.getStatus() == StatusProjetoEnum.ENCERRADO
                    && projeto.getDataTerminoReal() != null) {
                long dias = ChronoUnit.DAYS.between(projeto.getDataInicio(), projeto.getDataTerminoReal());
                somaDuracao += dias;
                quantidadeEncerrados++;
            }
        }

        Double mediaDuracao = quantidadeEncerrados == 0 ? null : somaDuracao / quantidadeEncerrados;
        long membrosUnicos = projetoRepositorio.contarMembrosAlocadosDistintos();

        return new RelatorioPortfolioResponse(
                quantidadePorStatus,
                orcamentoPorStatus,
                mediaDuracao,
                membrosUnicos
        );
    }
}
