package com.portfolio.model.service;

import org.springframework.stereotype.Component;

import com.portfolio.model.enumeracao.NivelRiscoEnum;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class CalculadoraRisco {

    private static final BigDecimal ORCAMENTO_MAXIMO_BAIXO = new BigDecimal("100000");
    private static final BigDecimal ORCAMENTO_MINIMO_ALTO = new BigDecimal("500000.01");

    public NivelRiscoEnum calcular(BigDecimal orcamento, LocalDate dataInicio, LocalDate dataPrevisaoTermino) {
        long meses = mesesEntre(dataInicio, dataPrevisaoTermino);

        boolean orcamentoAlto = orcamento.compareTo(ORCAMENTO_MINIMO_ALTO) >= 0;
        boolean prazoAlto = meses > 6;

        if (orcamentoAlto || prazoAlto) {
            return NivelRiscoEnum.ALTO;
        }

        boolean orcamentoMedio = orcamento.compareTo(ORCAMENTO_MAXIMO_BAIXO) > 0;
        boolean prazoMedio = meses > 3 && meses <= 6;

        if (orcamentoMedio || prazoMedio) {
            return NivelRiscoEnum.MEDIO;
        }

        return NivelRiscoEnum.BAIXO;
    }

    private long mesesEntre(LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio)) {
            return 0;
        }
        return ChronoUnit.MONTHS.between(inicio.withDayOfMonth(1), fim.withDayOfMonth(1));
    }
}
