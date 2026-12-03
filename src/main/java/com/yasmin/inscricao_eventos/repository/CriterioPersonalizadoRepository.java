package com.yasmin.inscricao_eventos.repository;

import com.yasmin.inscricao_eventos.model.CriterioPersonalizado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CriterioPersonalizadoRepository extends JpaRepository<CriterioPersonalizado, Integer> {
    List<CriterioPersonalizado> findByEventoIdOrderById(Integer eventoId);
    Optional<CriterioPersonalizado> findByIdAndEventoId(Integer id, Integer eventoId);
}
