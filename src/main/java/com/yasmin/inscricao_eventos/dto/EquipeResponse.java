package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.Equipe;
import java.util.List;

public record EquipeResponse(Integer id, String nome, String descricao, List<PessoaResumo> membros) {
    public static EquipeResponse de(Equipe e) {
        return new EquipeResponse(e.getId(), e.getNome(), e.getDescricao(),
            e.getMembros().stream().map(PessoaResumo::de).toList());
    }
}
