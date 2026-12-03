package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.Sessao;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Sessão da programação. Na versão pública, observacoesInternas é sempre null e
 * conflitos vem vazio; só a equipe do evento recebe esses campos preenchidos.
 */
public record SessaoResponse(
    Integer id, Integer eventoId, String titulo, String descricao,
    LocalDateTime inicio, LocalDateTime fim,
    String local, String categoria, String responsavel, String palestrantes,
    String observacoesInternas, List<Integer> conflitos, boolean interna
) {
    public static SessaoResponse publica(Sessao s) {
        return new SessaoResponse(s.getId(), s.getEvento().getId(), s.getTitulo(), s.getDescricao(),
            s.getInicio(), s.getFim(), s.getLocal(), s.getCategoria(), s.getResponsavel(), s.getPalestrantes(),
            null, List.of(), false);
    }

    public static SessaoResponse daEquipe(Sessao s, List<Integer> conflitos) {
        return new SessaoResponse(s.getId(), s.getEvento().getId(), s.getTitulo(), s.getDescricao(),
            s.getInicio(), s.getFim(), s.getLocal(), s.getCategoria(), s.getResponsavel(), s.getPalestrantes(),
            s.getObservacoesInternas(), conflitos, s.isInterna());
    }
}
