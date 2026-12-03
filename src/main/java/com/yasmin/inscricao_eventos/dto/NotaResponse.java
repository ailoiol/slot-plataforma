package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.EquipeNota;
import com.yasmin.inscricao_eventos.model.TipoNota;
import java.time.LocalDateTime;

public record NotaResponse(Integer id, TipoNota tipo, String texto, boolean concluida,
                           PessoaResumo autor, LocalDateTime criadoEm, LocalDateTime atualizadoEm) {
    public static NotaResponse de(EquipeNota n) {
        return new NotaResponse(n.getId(), n.getTipo(), n.getTexto(), n.isConcluida(),
            n.getAutor() == null ? null : PessoaResumo.de(n.getAutor()), n.getCriadoEm(), n.getAtualizadoEm());
    }
}
