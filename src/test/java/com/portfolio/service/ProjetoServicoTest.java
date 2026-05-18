package com.portfolio.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.portfolio.exception.NegocioException;
import com.portfolio.model.dto.request.AtualizarStatusRequest;
import com.portfolio.model.entity.Projeto;
import com.portfolio.model.enumeracao.StatusProjetoEnum;
import com.portfolio.model.mapper.ProjetoMapper;
import com.portfolio.model.repository.ProjetoRepository;
import com.portfolio.model.service.ValidadorTransicaoStatus;


@ExtendWith(MockitoExtension.class)
class ProjetoServicoTest {

	@Mock
	private ProjetoRepository projetoRepository;
	@Mock
	private ProjetoMapper projetoMapper;
	@Mock
	private AlocacaoProjetoService alocacaoProjetoService;
	@Mock
	private ValidacaoMembroService validacaoMembroService;
	@Mock
	private ValidadorTransicaoStatus validadorTransicaoStatus;

	@InjectMocks
	private ProjetoService projetoService;

	@Test
	void deveRejeitarExclusaoQuandoStatusImpede() {
		Projeto projeto = Projeto.builder().id(1L).status(StatusProjetoEnum.EM_ANDAMENTO).build();
		when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));

		assertThatThrownBy(() -> projetoService.excluir(1L)).isInstanceOf(NegocioException.class);
	}

	@Test
	void deveExigirDataRealParaEncerrar() {
		Projeto projeto = Projeto.builder().id(1L).status(StatusProjetoEnum.EM_ANDAMENTO).dataTerminoReal(null).build();
		when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));

		assertThatThrownBy(
				() -> projetoService.atualizarStatus(1L, new AtualizarStatusRequest(StatusProjetoEnum.ENCERRADO)))
				.isInstanceOf(NegocioException.class);
	}

	@Test
	void deveExcluirQuandoStatusPermite() {
		Projeto projeto = Projeto.builder().id(1L).status(StatusProjetoEnum.EM_ANALISE).build();
		when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));

		projetoService.excluir(1L);

		verify(projetoRepository).delete(projeto);
	}
}
