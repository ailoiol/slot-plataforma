package com.yasmin.inscricao_eventos.repository;

import com.yasmin.inscricao_eventos.model.EventoMembro;
import com.yasmin.inscricao_eventos.model.PapelMembro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EventoMembroRepository extends JpaRepository<EventoMembro, Integer> {

    Optional<EventoMembro> findByEventoIdAndUsuarioId(Integer eventoId, Integer usuarioId);

    @Query("select m from EventoMembro m join fetch m.usuario where m.evento.id = :eventoId order by m.papel, m.usuario.nome")
    List<EventoMembro> listarPorEvento(@Param("eventoId") Integer eventoId);

    @Query("select m from EventoMembro m join fetch m.evento e where m.usuario.id = :usuarioId order by e.dataInicio desc")
    List<EventoMembro> listarPorUsuario(@Param("usuarioId") Integer usuarioId);

    boolean existsByUsuarioId(Integer usuarioId);

    long countByEventoIdAndPapel(Integer eventoId, PapelMembro papel);
}
