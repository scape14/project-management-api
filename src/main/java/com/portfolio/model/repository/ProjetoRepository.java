package com.portfolio.model.repository;

import com.portfolio.model.entity.Projeto;
import com.portfolio.model.enumeracao.StatusProjetoEnum;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjetoRepository extends JpaRepository<Projeto, Long>, JpaSpecificationExecutor<Projeto> {

    @Query("""
            SELECT COUNT(p) FROM Projeto p
            JOIN p.alocacoes a
            WHERE a.idMembro = :idMembro
              AND p.status NOT IN :statusInativos
            """)
    long contarProjetosAtivosPorIdMembro(
            @Param("idMembro") Long idMembro,
            @Param("statusInativos") List<StatusProjetoEnum> statusInativos
    );

    @Query("""
            SELECT COUNT(DISTINCT a.idMembro) FROM AlocacaoProjeto a
            """)
    long contarMembrosAlocadosDistintos();
}
