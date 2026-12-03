package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.CriterioPersonalizado;

public record CriterioResponse(Integer id, Integer eventoId, String campo, boolean obrigatorio) {
    public static CriterioResponse de(CriterioPersonalizado c) {
        return new CriterioResponse(c.getId(), c.getEvento().getId(), c.getCampo(), c.isObrigatorio());
    }
}
