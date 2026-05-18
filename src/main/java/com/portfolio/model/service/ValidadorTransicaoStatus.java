package com.portfolio.model.service;

import com.portfolio.model.enumeracao.StatusProjetoEnum;
import com.portfolio.exception.NegocioException;

import org.springframework.stereotype.Component;

@Component
public class ValidadorTransicaoStatus {

    public void validarTransicao(StatusProjetoEnum atual, StatusProjetoEnum alvo) {
        if (atual == alvo) {
            return;
        }

        if (alvo == StatusProjetoEnum.CANCELADO) {
            if (atual == StatusProjetoEnum.ENCERRADO) {
                throw new NegocioException("Projeto encerrado nao pode ser cancelado");
            }
            return;
        }

        if (atual == StatusProjetoEnum.CANCELADO || atual == StatusProjetoEnum.ENCERRADO) {
            throw new NegocioException("Status final nao permite alteracao para " + alvo);
        }

        if (alvo.getOrdem() != atual.getOrdem() + 1) {
            throw new NegocioException(
                    "Transicao invalida de " + atual + " para " + alvo + ". Nao e permitido pular etapas."
            );
        }
    }
}
