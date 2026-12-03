package com.yasmin.inscricao_eventos.repository;

import com.yasmin.inscricao_eventos.model.RespostaCriterio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface RespostaCriterioRepository extends JpaRepository<RespostaCriterio, Integer> {

    @Query("select r from RespostaCriterio r join fetch r.criterioPersonalizado where r.inscricao.id = :inscricaoId")
    List<RespostaCriterio> listarPorInscricao(@Param("inscricaoId") Integer inscricaoId);

    @Query("select r from RespostaCriterio r join fetch r.criterioPersonalizado join fetch r.inscricao i where i.evento.id = :eventoId")
    List<RespostaCriterio> listarPorEvento(@Param("eventoId") Integer eventoId);

    boolean existsByCriterioPersonalizadoId(Integer criterioId);

    @Query("select r from RespostaCriterio r join fetch r.criterioPersonalizado join fetch r.inscricao i where i.id in :ids")
    List<RespostaCriterio> listarPorInscricoes(@Param("ids") java.util.Collection<Integer> ids);

    @org.springframework.data.jpa.repository.Modifying
    @Query("delete from RespostaCriterio r where r.inscricao.id = :inscricaoId")
    void apagarDaInscricao(@Param("inscricaoId") Integer inscricaoId);
}
