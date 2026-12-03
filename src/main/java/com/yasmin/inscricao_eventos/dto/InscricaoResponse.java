package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.Inscricao;
import java.time.LocalDateTime;
import java.util.UUID;

/** Inscrição vista pelo responsável. O código é a base do QR Code. */
public record InscricaoResponse(
    Integer id, UUID codigo, String status, LocalDateTime criadoEm,
    String nomeParticipante, String cpfParticipante, String telefoneParticipante,
    boolean podeCancelar, EventoResponse evento, String motivoCancelamento
) {
    public static InscricaoResponse de(Inscricao i, boolean podeCancelar, LocalDateTime agora) {
        return new InscricaoResponse(i.getId(), i.getCodigo(), i.getStatus(), i.getCriadoEm(),
            i.getNomeParticipante(), i.getCpfParticipante(), i.getTelefoneParticipante(),
            podeCancelar, EventoResponse.de(i.getEvento(), agora), i.getMotivoCancelamento());
    }
}
