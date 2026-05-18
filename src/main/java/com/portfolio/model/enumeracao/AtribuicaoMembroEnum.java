package com.portfolio.model.enumeracao;

public enum AtribuicaoMembroEnum {
    FUNCIONARIO("funcionario"),
    GERENTE("gerente");

    private final String rotulo;

    AtribuicaoMembroEnum(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    public static AtribuicaoMembroEnum aPartirDoRotulo(String rotulo) {
        if (rotulo == null) {
            throw new IllegalArgumentException("Atribuicao obrigatoria");
        }
        String normalizado = rotulo.trim().toLowerCase();
        for (AtribuicaoMembroEnum valor : values()) {
            if (valor.rotulo.equals(normalizado)) {
                return valor;
            }
        }
        throw new IllegalArgumentException("Atribuicao invalida: " + rotulo);
    }
}
