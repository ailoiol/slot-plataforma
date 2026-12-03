package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.EventoMembro;
import com.yasmin.inscricao_eventos.model.PapelMembro;

public record MembroResponse(Integer usuarioId, String nome, String email, PapelMembro papel) {
    public static MembroResponse de(EventoMembro m) {
        return new MembroResponse(m.getUsuario().getId(), m.getUsuario().getNome(), m.getUsuario().getEmail(), m.getPapel());
    }
}
