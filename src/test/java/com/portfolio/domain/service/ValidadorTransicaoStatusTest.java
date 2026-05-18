package com.portfolio.domain.service;


import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.portfolio.exception.NegocioException;
import com.portfolio.model.enumeracao.StatusProjetoEnum;
import com.portfolio.model.service.ValidadorTransicaoStatus;

class ValidadorTransicaoStatusTest {

    private ValidadorTransicaoStatus validador;

    @BeforeEach
    void configurar() {
        validador = new ValidadorTransicaoStatus();
    }

    @Test
    void devePermitirTransicaoSequencial() {
        assertThatCode(() -> validador.validarTransicao(
        		StatusProjetoEnum.EM_ANALISE,
        		StatusProjetoEnum.ANALISE_REALIZADA
        )).doesNotThrowAnyException();
    }

    @Test
    void deveRejeitarPuloDeEtapa() {
        assertThatThrownBy(() -> validador.validarTransicao(
        		StatusProjetoEnum.EM_ANALISE,
        		StatusProjetoEnum.INICIADO
        )).isInstanceOf(NegocioException.class);
    }

    @Test
    void devePermitirCancelamentoDeStatusNaoEncerrado() {
        assertThatCode(() -> validador.validarTransicao(
        		StatusProjetoEnum.EM_ANDAMENTO,
        		StatusProjetoEnum.CANCELADO
        )).doesNotThrowAnyException();
    }

    @Test
    void deveRejeitarCancelamentoQuandoEncerrado() {
        assertThatThrownBy(() -> validador.validarTransicao(
        		StatusProjetoEnum.ENCERRADO,
        		StatusProjetoEnum.CANCELADO
        )).isInstanceOf(NegocioException.class);
    }

    @Test
    void deveRejeitarAlteracaoDeStatusFinal() {
        assertThatThrownBy(() -> validador.validarTransicao(
        		StatusProjetoEnum.CANCELADO,
        		StatusProjetoEnum.EM_ANALISE
        )).isInstanceOf(NegocioException.class);
    }
}
