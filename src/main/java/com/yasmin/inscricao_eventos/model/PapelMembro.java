package com.yasmin.inscricao_eventos.model;

/** Papel de um usuário dentro de um evento específico. */
public enum PapelMembro {
    /** Gerencia tudo do evento: dados, equipe, inscritos, programação. */
    ADMIN,
    /** Opera o evento (inscritos, check-in), sem alterar configurações. */
    EQUIPE
}
