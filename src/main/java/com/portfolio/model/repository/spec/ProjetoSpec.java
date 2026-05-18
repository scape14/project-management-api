package com.portfolio.model.repository.spec;

import com.portfolio.model.entity.Projeto;
import com.portfolio.model.enumeracao.StatusProjetoEnum;

import org.springframework.data.jpa.domain.Specification;

public final class ProjetoSpec {

    private ProjetoSpec() {
    }

    public static Specification<Projeto> filtrar(String nome, StatusProjetoEnum status, Long idMembroGerente) {
        return Specification.where(nomeContem(nome))
                .and(possuiStatus(status))
                .and(possuiGerente(idMembroGerente));
    }

    private static Specification<Projeto> nomeContem(String nome) {
        return (raiz, consulta, construtor) -> {
            if (nome == null || nome.isBlank()) {
                return construtor.conjunction();
            }
            return construtor.like(construtor.lower(raiz.get("nome")), "%" + nome.toLowerCase() + "%");
        };
    }

    private static Specification<Projeto> possuiStatus(StatusProjetoEnum status) {
        return (raiz, consulta, construtor) -> {
            if (status == null) {
                return construtor.conjunction();
            }
            return construtor.equal(raiz.get("status"), status);
        };
    }

    private static Specification<Projeto> possuiGerente(Long idMembroGerente) {
        return (raiz, consulta, construtor) -> {
            if (idMembroGerente == null) {
                return construtor.conjunction();
            }
            return construtor.equal(raiz.get("idMembroGerente"), idMembroGerente);
        };
    }
}
