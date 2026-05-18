package com.portfolio.controller;

import com.portfolio.model.entity.MembroExterno;
import com.portfolio.model.enumeracao.AtribuicaoMembroEnum;
import com.portfolio.exception.NotFoundException;
import com.portfolio.model.dto.integration.CriarMembroExternoRequest;
import com.portfolio.model.dto.integration.MembroExternoDto;
import com.portfolio.model.repository.MembroExternoRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/externo/membros")
@RequiredArgsConstructor
@Tag(name = "Membros Externos", description = "API mock para gerenciamento de membros externos")
public class MembroExternoController {

    private final MembroExternoRepository repository;

    @PostMapping
    @Operation(summary = "Criar membro externo", description = "Cria um novo membro externo no sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Membro criado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public MembroExternoDto criar(@Valid @RequestBody CriarMembroExternoRequest request) {
        AtribuicaoMembroEnum atribuicao = AtribuicaoMembroEnum.aPartirDoRotulo(request.atribuicao());
        MembroExterno membro = MembroExterno.builder()
                .nome(request.nome())
                .atribuicao(atribuicao)
                .build();
        membro = repository.save(membro);
        return paraDto(membro);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar membro por ID", description = "Busca um membro externo específico pelo seu ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Membro encontrado"),
        @ApiResponse(responseCode = "404", description = "Membro não encontrado")
    })
    public MembroExternoDto buscarPorId(
            @Parameter(description = "ID do membro", required = true) @PathVariable Long id) {
        MembroExterno membro = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Membro nao encontrado: " + id));
        return paraDto(membro);
    }

    private MembroExternoDto paraDto(MembroExterno membro) {
        return new MembroExternoDto(
                membro.getId(),
                membro.getNome(),
                membro.getAtribuicao().getRotulo()
        );
    }
}
