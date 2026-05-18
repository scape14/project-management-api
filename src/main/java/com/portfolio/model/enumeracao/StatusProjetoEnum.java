package com.portfolio.model.enumeracao;

import java.util.EnumSet;
import java.util.Set;

public enum StatusProjetoEnum {
    EM_ANALISE(0),
    ANALISE_REALIZADA(1),
    ANALISE_APROVADA(2),
    INICIADO(3),
    PLANEJADO(4),
    EM_ANDAMENTO(5),
    ENCERRADO(6),
    CANCELADO(-1);

    private final int ordem;

    StatusProjetoEnum(int ordem) {
        this.ordem = ordem;
    }

    public int getOrdem() {
        return ordem;
    }

    public boolean isFinal() {
        return this == ENCERRADO || this == CANCELADO;
    }

    public boolean impedeExclusao() {
        return this == INICIADO || this == EM_ANDAMENTO || this == ENCERRADO;
    }

    public boolean isAtivoParaLimiteMembro() {
        return this != ENCERRADO && this != CANCELADO;
    }

    public static Set<StatusProjetoEnum> statusAtivos() {
        return EnumSet.complementOf(EnumSet.of(ENCERRADO, CANCELADO));
    }
}
