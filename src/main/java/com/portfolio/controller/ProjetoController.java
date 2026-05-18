package com.portfolio.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.portfolio.model.enumeracao.StatusProjetoEnum;
import com.portfolio.model.dto.request.AlocacaoRequest;
import com.portfolio.model.dto.request.AtualizarProjetoRequest;
import com.portfolio.model.dto.request.AtualizarStatusRequest;
import com.portfolio.model.dto.request.ProjetoRequest;
import com.portfolio.model.dto.response.ProjetoResponse;
import com.portfolio.service.ProjetoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/projetos")
@RequiredArgsConstructor
@Tag(name = "Projetos")
public class ProjetoController {

    private final ProjetoService projetoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar projeto", description = "Cria um novo projeto no portfolio")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Projeto criado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ProjetoResponse criar(@Valid @RequestBody ProjetoRequest request) {
        return projetoService.criar(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar projeto por id", description = "Busca um projeto específico pelo seu ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Projeto encontrado"),
        @ApiResponse(responseCode = "404", description = "Projeto não encontrado")
    })
    public ProjetoResponse buscarPorId(
            @Parameter(description = "ID do projeto", required = true) @PathVariable Long id) {
        return projetoService.buscarPorId(id);
    }

    @GetMapping
    @Operation(summary = "Listar projetos", description = "Lista todos os projetos com suporte a paginação e filtros")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de projetos retornada com sucesso")
    })
    public Page<ProjetoResponse> listar(
            @Parameter(description = "Nome do projeto para filtro") @RequestParam(required = false) String nome,
            @Parameter(description = "Status do projeto para filtro") @RequestParam(required = false) StatusProjetoEnum status,
            @Parameter(description = "ID do membro gerente para filtro") @RequestParam(required = false) Long idMembroGerente,
            @PageableDefault(size = 20, sort = "nome") Pageable paginacao
    ) {
        return projetoService.listar(nome, status, idMembroGerente, paginacao);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar projeto", description = "Atualiza os dados de um projeto existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Projeto atualizado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Projeto não encontrado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ProjetoResponse atualizar(
            @Parameter(description = "ID do projeto", required = true) @PathVariable Long id,
            @Valid @RequestBody AtualizarProjetoRequest request
    ) {
        return projetoService.atualizar(id, request);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Atualizar status do projeto", description = "Atualiza o status de um projeto existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status atualizado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Projeto não encontrado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou transição de status não permitida")
    })
    public ProjetoResponse atualizarStatus(
            @Parameter(description = "ID do projeto", required = true) @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusRequest request
    ) {
        return projetoService.atualizarStatus(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir projeto", description = "Exclui um projeto do portfolio")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Projeto excluído com sucesso"),
        @ApiResponse(responseCode = "404", description = "Projeto não encontrado")
    })
    public void excluir(
            @Parameter(description = "ID do projeto", required = true) @PathVariable Long id) {
        projetoService.excluir(id);
    }

    @PostMapping("/{id}/membros")
    @Operation(summary = "Alocar membro ao projeto", description = "Adiciona um membro à equipe do projeto")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Membro adicionado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Projeto ou membro não encontrado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ProjetoResponse adicionarMembro(
            @Parameter(description = "ID do projeto", required = true) @PathVariable Long id,
            @Valid @RequestBody AlocacaoRequest request
    ) {
        return projetoService.adicionarMembro(id, request.idMembro());
    }

    @DeleteMapping("/{id}/membros/{idMembro}")
    @Operation(summary = "Remover membro do projeto", description = "Remove um membro da equipe do projeto")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Membro removido com sucesso"),
        @ApiResponse(responseCode = "404", description = "Projeto ou membro não encontrado")
    })
    public ProjetoResponse removerMembro(
            @Parameter(description = "ID do projeto", required = true) @PathVariable Long id,
            @Parameter(description = "ID do membro", required = true) @PathVariable Long idMembro) {
        return projetoService.removerMembro(id, idMembro);
    }
}
