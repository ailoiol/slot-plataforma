package com.yasmin.inscricao_eventos.dto;

import java.time.LocalDate;
import java.util.List;

/** Resumo de presença: quantos entraram em cada dia do evento, de quantas inscrições ativas. */
public record PresencaResponse(int inscricoesAtivas, List<Dia> dias) {
    public record Dia(LocalDate dia, int presentes) {}
}
