package com.portfolio.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.portfolio.model.enumeracao.NivelRiscoEnum;
import com.portfolio.model.service.CalculadoraRisco;

class CalculadoraRiscoTest {

    private CalculadoraRisco calculadora;

    @BeforeEach
    void configurar() {
        calculadora = new CalculadoraRisco();
    }

    @Test
    void deveRetornarBaixoQuandoOrcamentoEPrazoSaoBaixos() {
        NivelRiscoEnum risco = calculadora.calcular(
                new BigDecimal("80000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 1)
        );
        assertThat(risco).isEqualTo(NivelRiscoEnum.BAIXO);
    }

    @Test
    void deveRetornarMedioQuandoOrcamentoEstaEntreLimites() {
    	NivelRiscoEnum risco = calculadora.calcular(
                new BigDecimal("200000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 2, 1)
        );
        assertThat(risco).isEqualTo(NivelRiscoEnum.MEDIO);
    }

    @Test
    void deveRetornarMedioQuandoPrazoEstaEntreTresESeisMeses() {
    	NivelRiscoEnum risco = calculadora.calcular(
                new BigDecimal("50000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 1)
        );
        assertThat(risco).isEqualTo(NivelRiscoEnum.MEDIO);
    }

    @Test
    void deveRetornarAltoQuandoOrcamentoExcedeLimite() {
    	NivelRiscoEnum risco = calculadora.calcular(
                new BigDecimal("600000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 2, 1)
        );
        assertThat(risco).isEqualTo(NivelRiscoEnum.ALTO);
    }

    @Test
    void deveRetornarAltoQuandoPrazoExcedeSeisMeses() {
    	NivelRiscoEnum risco = calculadora.calcular(
                new BigDecimal("50000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 9, 1)
        );
        assertThat(risco).isEqualTo(NivelRiscoEnum.ALTO);
    }
}
