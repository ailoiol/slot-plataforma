package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.Inscricao;
import java.time.LocalDateTime;
import java.util.Map;

/** Linha da lista de inscritos, vista pela equipe do evento. Respostas: criterioId -> valor. */
public record InscritoResponse(
    Integer id, String status, LocalDateTime criadoEm,
    String nomeParticipante, String cpfParticipante, String telefoneParticipante,
    PessoaResumo responsavel, String emailResponsavel,
    Map<Integer, String> respostas, String motivoCancelamento
) {
    public static InscritoResponse de(Inscricao i, Map<Integer, String> respostas) {
        return new InscritoResponse(i.getId(), i.getStatus(), i.getCriadoEm(),
            i.getNomeParticipante(), i.getCpfParticipante(), i.getTelefoneParticipante(),
            PessoaResumo.de(i.getResponsavel()), i.getResponsavel().getEmail(), respostas, i.getMotivoCancelamento());
    }
}
