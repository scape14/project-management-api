package com.portfolio.service;

import com.portfolio.model.entity.Projeto;
import com.portfolio.model.enumeracao.StatusProjetoEnum;
import com.portfolio.model.service.ValidadorTransicaoStatus;
import com.portfolio.model.dto.request.AtualizarProjetoRequest;
import com.portfolio.model.dto.request.AtualizarStatusRequest;
import com.portfolio.model.dto.request.ProjetoRequest;
import com.portfolio.model.dto.response.ProjetoResponse;
import com.portfolio.exception.NegocioException;
import com.portfolio.exception.NotFoundException;
import com.portfolio.model.mapper.ProjetoMapper;
import com.portfolio.model.repository.ProjetoRepository;
import com.portfolio.model.repository.spec.ProjetoSpec;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ProjetoService {

    private final ProjetoRepository projetoRepositorio;
    private final ProjetoMapper projetoMapeador;
    private final AlocacaoProjetoService alocacaoProjetoServico;
    private final ValidacaoMembroService validacaoMembroServico;
    private final ValidadorTransicaoStatus validadorTransicaoStatus;

    @Transactional
    public ProjetoResponse criar(ProjetoRequest request) {
        validarDatas(request.dataInicio(), request.dataPrevisaoTermino());
        validacaoMembroServico.exigirGerente(request.idMembroGerente());

        Projeto projeto = Projeto.builder()
                .nome(request.nome())
                .dataInicio(request.dataInicio())
                .dataPrevisaoTermino(request.dataPrevisaoTermino())
                .dataTerminoReal(request.dataTerminoReal())
                .orcamentoTotal(request.orcamentoTotal())
                .descricao(request.descricao())
                .idMembroGerente(request.idMembroGerente())
                .status(StatusProjetoEnum.EM_ANALISE)
                .build();

        alocacaoProjetoServico.substituirAlocacoes(projeto, request.idsMembros());
        projeto = projetoRepositorio.save(projeto);
        return projetoMapeador.response(projeto);
    }

    @Transactional(readOnly = true)
    public ProjetoResponse buscarPorId(Long id) {
        return projetoMapeador.response(obterProjeto(id));
    }

    @Transactional(readOnly = true)
    public Page<ProjetoResponse> listar(
            String nome,
            StatusProjetoEnum status,
            Long idMembroGerente,
            Pageable paginacao
    ) {
        Specification<Projeto> especificacao = ProjetoSpec.filtrar(nome, status, idMembroGerente);
        return projetoRepositorio.findAll(especificacao, paginacao).map(projetoMapeador::response);
    }

    @Transactional
    public ProjetoResponse atualizar(Long id, AtualizarProjetoRequest request) {
        Projeto projeto = obterProjeto(id);
        if (projeto.getStatus().isFinal()) {
            throw new NegocioException("Projeto finalizado nao pode ser alterado");
        }

        validarDatas(request.dataInicio(), request.dataPrevisaoTermino());
        validacaoMembroServico.exigirGerente(request.idMembroGerente());

        projeto.setNome(request.nome());
        projeto.setDataInicio(request.dataInicio());
        projeto.setDataPrevisaoTermino(request.dataPrevisaoTermino());
        projeto.setDataTerminoReal(request.dataTerminoReal());
        projeto.setOrcamentoTotal(request.orcamentoTotal());
        projeto.setDescricao(request.descricao());
        projeto.setIdMembroGerente(request.idMembroGerente());

        return projetoMapeador.response(projetoRepositorio.save(projeto));
    }

    @Transactional
    public ProjetoResponse atualizarStatus(Long id, AtualizarStatusRequest request) {
        Projeto projeto = obterProjeto(id);
        validadorTransicaoStatus.validarTransicao(projeto.getStatus(), request.status());

        if (request.status() == StatusProjetoEnum.ENCERRADO && projeto.getDataTerminoReal() == null) {
            throw new NegocioException("Informe a data real de termino antes de encerrar o projeto");
        }

        projeto.setStatus(request.status());
        return projetoMapeador.response(projetoRepositorio.save(projeto));
    }

    @Transactional
    public void excluir(Long id) {
        Projeto projeto = obterProjeto(id);
        if (projeto.getStatus().impedeExclusao()) {
            throw new NegocioException("Projeto nao pode ser excluido no status atual");
        }
        projetoRepositorio.delete(projeto);
    }

    @Transactional
    public ProjetoResponse adicionarMembro(Long id, Long idMembro) {
        Projeto projeto = obterProjeto(id);
        if (projeto.getStatus().isFinal()) {
            throw new NegocioException("Projeto finalizado nao permite alteracao de equipe");
        }
        alocacaoProjetoServico.adicionarAlocacao(projeto, idMembro);
        return projetoMapeador.response(projetoRepositorio.save(projeto));
    }

    @Transactional
    public ProjetoResponse removerMembro(Long id, Long idMembro) {
        Projeto projeto = obterProjeto(id);
        if (projeto.getStatus().isFinal()) {
            throw new NegocioException("Projeto finalizado nao permite alteracao de equipe");
        }
        alocacaoProjetoServico.removerAlocacao(projeto, idMembro);
        return projetoMapeador.response(projetoRepositorio.save(projeto));
    }

    private Projeto obterProjeto(Long id) {
        return projetoRepositorio.findById(id)
                .orElseThrow(() -> new NotFoundException("Projeto nao encontrado: " + id));
    }

    private void validarDatas(LocalDate dataInicio, LocalDate dataPrevisaoTermino) {
        if (dataPrevisaoTermino.isBefore(dataInicio)) {
            throw new NegocioException("Previsao de termino deve ser igual ou posterior a data de inicio");
        }
    }
}
