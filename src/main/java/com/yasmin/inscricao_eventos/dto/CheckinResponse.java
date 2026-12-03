package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.Inscricao;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** jaRegistrado=true: a pessoa já tinha entrado hoje, às registradoEm. Não é erro, é aviso. */
public record CheckinResponse(Integer inscricaoId, String nomeParticipante, LocalDate dia,
                              LocalDateTime registradoEm, boolean jaRegistrado) {
    public static CheckinResponse de(Inscricao i, LocalDate dia, LocalDateTime registradoEm, boolean jaRegistrado) {
        return new CheckinResponse(i.getId(), i.getNomeParticipante(), dia, registradoEm, jaRegistrado);
    }
}
