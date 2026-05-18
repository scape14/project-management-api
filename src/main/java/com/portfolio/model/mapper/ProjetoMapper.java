package com.portfolio.model.mapper;

import com.portfolio.model.entity.Projeto;
import com.portfolio.model.enumeracao.NivelRiscoEnum;
import com.portfolio.model.service.CalculadoraRisco;
import com.portfolio.model.dto.response.ProjetoResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProjetoMapper {

    private final CalculadoraRisco calculadoraRisco;

    public ProjetoResponse response(Projeto projeto) {
        NivelRiscoEnum nivelRisco = calculadoraRisco.calcular(
                projeto.getOrcamentoTotal(),
                projeto.getDataInicio(),
                projeto.getDataPrevisaoTermino()
        );
        List<Long> idsMembros = projeto.getAlocacoes().stream()
                .map(a -> a.getIdMembro())
                .toList();
        return new ProjetoResponse(
                projeto.getId(),
                projeto.getNome(),
                projeto.getDataInicio(),
                projeto.getDataPrevisaoTermino(),
                projeto.getDataTerminoReal(),
                projeto.getOrcamentoTotal(),
                projeto.getDescricao(),
                projeto.getIdMembroGerente(),
                projeto.getStatus(),
                nivelRisco,
                idsMembros
        );
    }
}
