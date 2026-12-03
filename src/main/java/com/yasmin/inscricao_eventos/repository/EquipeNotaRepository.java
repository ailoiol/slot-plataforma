package com.yasmin.inscricao_eventos.repository;

import com.yasmin.inscricao_eventos.model.EquipeNota;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EquipeNotaRepository extends JpaRepository<EquipeNota, Integer> {

    @EntityGraph(attributePaths = "autor")
    List<EquipeNota> findByEquipeIdOrderByCriadoEmAsc(Integer equipeId);

    Optional<EquipeNota> findByIdAndEquipeId(Integer id, Integer equipeId);
}
