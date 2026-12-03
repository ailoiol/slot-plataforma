package com.yasmin.inscricao_eventos.repository;

import com.yasmin.inscricao_eventos.model.Equipe;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EquipeRepository extends JpaRepository<Equipe, Integer> {

    @EntityGraph(attributePaths = "membros")
    List<Equipe> findByEventoIdOrderByNome(Integer eventoId);

    @EntityGraph(attributePaths = "membros")
    Optional<Equipe> findByIdAndEventoId(Integer id, Integer eventoId);

    boolean existsByEventoIdAndNomeIgnoreCaseAndIdNot(Integer eventoId, String nome, Integer id);

    /** Quem sai da organização do evento sai também das equipes dele. */
    @Modifying
    @Query(value = """
        DELETE FROM equipe_membro em USING equipe e
        WHERE em.equipe_id = e.id AND e.evento_id = :eventoId AND em.usuario_id = :usuarioId""", nativeQuery = true)
    void removerDasEquipes(@Param("eventoId") Integer eventoId, @Param("usuarioId") Integer usuarioId);
}
