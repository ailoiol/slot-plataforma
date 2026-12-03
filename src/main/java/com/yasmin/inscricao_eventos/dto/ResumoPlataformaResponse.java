package com.yasmin.inscricao_eventos.dto;

import java.util.List;

/** Números gerais da plataforma para a administração. */
public record ResumoPlataformaResponse(
    long contas, long administradores, long organizadores, long participantes,
    long eventosAtivos, long eventosCancelados, long inscricoesAtivas,
    List<EventoResponse> proximosEventos
) {}
