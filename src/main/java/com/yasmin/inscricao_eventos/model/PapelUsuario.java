package com.yasmin.inscricao_eventos.model;

/** Papel global da conta na plataforma. */
public enum PapelUsuario {
    /** Administra a plataforma inteira: todos os eventos e usuários. */
    ADMIN,
    /** Pode criar eventos; vira administrador dos eventos que cria. */
    ORGANIZADOR,
    /** Conta comum: se inscreve e acompanha as próprias inscrições. */
    PARTICIPANTE
}
