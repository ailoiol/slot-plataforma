package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.Evento;
import com.yasmin.inscricao_eventos.model.StatusEvento;
import java.time.LocalDateTime;

public record EventoResponse(
    Integer id, String slug, String titulo, String descricao,
    LocalDateTime dataInicio, LocalDateTime dataFim,
    String localNome, String localEndereco, String capaUrl, String corDestaque,
    LocalDateTime inscricoesInicio, LocalDateTime inscricoesFim,
    Integer vagasTotais, Integer vagasOcupadas, Integer vagasDisponiveis,
    StatusEvento status, boolean inscricoesAbertas,
    PessoaResumo organizador
) {
    public static EventoResponse de(Evento e, LocalDateTime agora) {
        StatusEvento status = e.calcularStatus(agora);
        return new EventoResponse(e.getId(), e.getSlug(), e.getTitulo(), e.getDescricao(),
            e.getDataInicio(), e.getDataFim(), e.getLocalNome(), e.getLocalEndereco(), e.getCapaUrl(), e.getCorDestaque(),
            e.getInscricoesInicio(), e.getInscricoesFim(),
            e.getVagasTotais(), e.getVagasOcupadas(), e.getVagasDisponiveis(),
            status, status == StatusEvento.ABERTO,
            PessoaResumo.de(e.getOrganizador()));
    }
}
