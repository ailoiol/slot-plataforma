package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.RespostaCriterio;

public record RespostaResponse(Integer criterioId, String pergunta, String valor) {
    public static RespostaResponse de(RespostaCriterio r) {
        return new RespostaResponse(r.getCriterioPersonalizado().getId(), r.getCriterioPersonalizado().getCampo(), r.getValor());
    }
}
