package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.PapelMembro;

/** Evento visto por quem faz parte da equipe dele. */
public record EventoDoMembroResponse(EventoResponse evento, PapelMembro meuPapel) {}
