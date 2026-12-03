package com.yasmin.inscricao_eventos.repository;

import com.yasmin.inscricao_eventos.model.Evento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EventoRepository extends JpaRepository<Evento, Integer> {

    Optional<Evento> findBySlug(String slug);

    boolean existsBySlug(String slug);

    long countByCanceladoEmIsNull();

    boolean existsBySlugAndIdNot(String slug, Integer id);

    List<Evento> findByCanceladoEmIsNullOrderByDataInicioAsc();

    /**
     * Trava a linha do evento até o fim da transação. Garante que duas inscrições
     * simultâneas não ocupem a mesma última vaga.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Evento e where e.id = :id")
    Optional<Evento> buscarParaAtualizar(@Param("id") Integer id);
}
