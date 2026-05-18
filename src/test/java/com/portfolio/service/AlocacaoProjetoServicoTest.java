package com.portfolio.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.portfolio.exception.NegocioException;
import com.portfolio.model.dto.integration.MembroExternoDto;
import com.portfolio.model.entity.Projeto;
import com.portfolio.model.enumeracao.StatusProjetoEnum;
import com.portfolio.model.repository.ProjetoRepository;

@ExtendWith(MockitoExtension.class)
class AlocacaoProjetoServicoTest {

    @Mock
    private ProjetoRepository projetoRepository;
    @Mock
    private ValidacaoMembroService validacaoMembroService;

    @InjectMocks
    private AlocacaoProjetoService alocacaoProjetoService;

    @Test
    void deveRejeitarMembroQueNaoEhFuncionario() {
        Projeto projeto = Projeto.builder()
                .id(1L)
                .status(StatusProjetoEnum.EM_ANALISE)
                .alocacoes(new ArrayList<>())
                .build();

        when(validacaoMembroService.exigirFuncionario(2L))
                .thenThrow(new NegocioException("Apenas membros com atribuicao 'funcionario' podem ser alocados"));

        assertThatThrownBy(() -> alocacaoProjetoService.adicionarAlocacao(projeto, 2L))
                .isInstanceOf(NegocioException.class);
    }

    @Test
    void deveRejeitarQuandoMembroExcedeLimiteDeProjetosAtivos() {
        Projeto projeto = Projeto.builder()
                .id(10L)
                .status(StatusProjetoEnum.PLANEJADO)
                .alocacoes(new ArrayList<>())
                .build();

        when(validacaoMembroService.exigirFuncionario(5L))
                .thenReturn(new MembroExternoDto(5L, "Ana", "funcionario"));
        when(projetoRepository.contarProjetosAtivosPorIdMembro(eq(5L), any()))
                .thenReturn(3L);
        when(projetoRepository.findById(10L)).thenReturn(Optional.of(projeto));

        assertThatThrownBy(() -> alocacaoProjetoService.adicionarAlocacao(projeto, 5L))
                .isInstanceOf(NegocioException.class);
    }
}
