package com.yasmin.inscricao_eventos.repository;

import com.yasmin.inscricao_eventos.model.Inscricao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface InscricaoRepository extends JpaRepository<Inscricao, Integer>, JpaSpecificationExecutor<Inscricao> {

    @Override
    @EntityGraph(attributePaths = "responsavel")
    Page<Inscricao> findAll(Specification<Inscricao> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "responsavel")
    List<Inscricao> findAll(Specification<Inscricao> spec, Sort sort);

    boolean existsByCpfParticipanteAndEventoIdAndStatusAndIdNot(String cpf, Integer eventoId, String status, Integer id);

    long countByStatus(String status);

    @EntityGraph(attributePaths = "evento")
    java.util.Optional<Inscricao> findByCodigoAndEventoId(java.util.UUID codigo, Integer eventoId);

    @EntityGraph(attributePaths = "evento")
    java.util.Optional<Inscricao> findByIdAndEventoId(Integer id, Integer eventoId);

    @Query("select i.evento.id from Inscricao i where i.id = :id")
    java.util.Optional<Integer> eventoDaInscricao(@Param("id") Integer id);

    boolean existsByCpfParticipanteAndEventoIdAndStatus(String cpf, Integer eventoId, String status);

    @Query("select i from Inscricao i join fetch i.evento where i.responsavel.id = :usuarioId order by i.criadoEm desc")
    List<Inscricao> listarPorResponsavel(@Param("usuarioId") Integer usuarioId);

    @Query("select i from Inscricao i join fetch i.responsavel where i.evento.id = :eventoId order by i.nomeParticipante")
    List<Inscricao> listarPorEvento(@Param("eventoId") Integer eventoId);

    @Modifying
    @Query("update Inscricao i set i.status = 'cancelada', i.atualizadoEm = CURRENT_TIMESTAMP where i.evento.id = :eventoId and i.status = 'ativa'")
    int cancelarTodasDoEvento(@Param("eventoId") Integer eventoId);
}
