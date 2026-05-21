package com.portfolio.service;

import com.portfolio.model.entity.AlocacaoProjeto;
import com.portfolio.model.entity.Projeto;
import com.portfolio.model.enumeracao.StatusProjetoEnum;
import com.portfolio.exception.NegocioException;
import com.portfolio.model.repository.ProjetoRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlocacaoProjetoService {

    private static final int MINIMO_MEMBROS = 1;
    private static final int MAXIMO_MEMBROS = 10;
    private static final int MAXIMO_PROJETOS_ATIVOS_POR_MEMBRO = 3;

    private final ProjetoRepository projetoRepositorio;
    private final ValidacaoMembroService validacaoMembroServico;

    public void substituirAlocacoes(Projeto projeto, List<Long> idsMembros) {
        validarQuantidadeMembros(idsMembros);
        if (projeto.getAlocacoes() == null) {
            throw new IllegalStateException("A lista de alocações do projeto deve estar inicializada.");
        }
        projeto.getAlocacoes().clear();
        for (Long idMembro : idsMembros) {
            adicionarAlocacao(projeto, idMembro, true);
        }
    }

    public void adicionarAlocacao(Projeto projeto, Long idMembro) {
        adicionarAlocacao(projeto, idMembro, false);
    }

    private void adicionarAlocacao(Projeto projeto, Long idMembro, boolean ignorarVerificacaoDuplicata) {
        if (!ignorarVerificacaoDuplicata) {
            validarQuantidadeMembros(projeto.getAlocacoes().size() + 1);
        }

        if (!ignorarVerificacaoDuplicata
                && projeto.getAlocacoes().stream().anyMatch(a -> a.getIdMembro().equals(idMembro))) {
            throw new NegocioException("Membro ja alocado neste projeto");
        }

        validacaoMembroServico.exigirFuncionario(idMembro);
        validarLimiteProjetosMembro(idMembro, projeto.getId());

        AlocacaoProjeto alocacao = AlocacaoProjeto.builder()
                .projeto(projeto)
                .idMembro(idMembro)
                .build();
        projeto.getAlocacoes().add(alocacao);
    }

    public void removerAlocacao(Projeto projeto, Long idMembro) {
        boolean removido = projeto.getAlocacoes().removeIf(a -> a.getIdMembro().equals(idMembro));
        if (!removido) {
            throw new NegocioException("Membro nao esta alocado neste projeto");
        }
        if (projeto.getAlocacoes().isEmpty()) {
            throw new NegocioException("Projeto deve manter no minimo 1 membro alocado");
        }
    }

    private void validarQuantidadeMembros(int quantidade) {
        if (quantidade < MINIMO_MEMBROS || quantidade > MAXIMO_MEMBROS) {
            throw new NegocioException(
                    "Projeto deve ter entre " + MINIMO_MEMBROS + " e " + MAXIMO_MEMBROS + " membros"
            );
        }
    }

    private void validarQuantidadeMembros(List<Long> idsMembros) {
        if (idsMembros == null || idsMembros.size() < MINIMO_MEMBROS || idsMembros.size() > MAXIMO_MEMBROS) {
            throw new NegocioException(
                    "Projeto deve ter entre " + MINIMO_MEMBROS + " e " + MAXIMO_MEMBROS + " membros"
            );
        }
        long distintos = idsMembros.stream().distinct().count();
        if (distintos != idsMembros.size()) {
            throw new NegocioException("Membros duplicados na alocacao");
        }
    }

    private void validarLimiteProjetosMembro(Long idMembro, Long idProjetoAtual) {
        long quantidadeAtiva = projetoRepositorio.contarProjetosAtivosPorIdMembro(
                idMembro,
                List.of(StatusProjetoEnum.ENCERRADO, StatusProjetoEnum.CANCELADO)
        );

        boolean jaNoProjeto = false;
        if (idProjetoAtual != null) {
            jaNoProjeto = projetoRepositorio.findById(idProjetoAtual)
                    .map(p -> p.getAlocacoes().stream().anyMatch(a -> a.getIdMembro().equals(idMembro)))
                    .orElse(false);
        }

        if (!jaNoProjeto && quantidadeAtiva >= MAXIMO_PROJETOS_ATIVOS_POR_MEMBRO) {
            throw new NegocioException("Membro ja esta alocado em 3 projetos ativos");
        }
    }
}
