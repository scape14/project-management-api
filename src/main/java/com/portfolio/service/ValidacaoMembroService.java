package com.portfolio.service;

import com.portfolio.model.enumeracao.AtribuicaoMembroEnum;
import com.portfolio.exception.NegocioException;
import com.portfolio.service.integration.ClienteApiMembro;
import com.portfolio.model.dto.integration.MembroExternoDto;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValidacaoMembroService {

    private final ClienteApiMembro clienteApiMembro;

    public MembroExternoDto exigirGerente(Long idMembro) {
        MembroExternoDto membro = clienteApiMembro.buscarPorId(idMembro);
        if (!AtribuicaoMembroEnum.GERENTE.getRotulo().equalsIgnoreCase(membro.atribuicao())) {
            throw new NegocioException("Gerente responsavel deve possuir atribuicao 'gerente'");
        }
        return membro;
    }

    public MembroExternoDto exigirFuncionario(Long idMembro) {
        MembroExternoDto membro = clienteApiMembro.buscarPorId(idMembro);
        if (!AtribuicaoMembroEnum.FUNCIONARIO.getRotulo().equalsIgnoreCase(membro.atribuicao())) {
            throw new NegocioException("Apenas membros com atribuicao 'funcionario' podem ser alocados");
        }
        return membro;
    }
}
