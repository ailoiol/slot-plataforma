package com.yasmin.inscricao_eventos.repository;

import com.yasmin.inscricao_eventos.model.Sessao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SessaoRepository extends JpaRepository<Sessao, Integer> {
    List<Sessao> findByEventoIdOrderByInicioAscLocalAsc(Integer eventoId);
    List<Sessao> findByEventoIdAndInternaOrderByInicioAscLocalAsc(Integer eventoId, boolean interna);
    Optional<Sessao> findByIdAndEventoId(Integer id, Integer eventoId);
}
