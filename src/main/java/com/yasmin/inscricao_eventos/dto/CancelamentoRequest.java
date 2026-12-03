package com.yasmin.inscricao_eventos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cancelamento pela administração do evento: o motivo é mostrado ao participante. */
public record CancelamentoRequest(
    @NotBlank(message = "Informe o motivo do cancelamento") @Size(max = 500, message = "Motivo muito longo") String motivo
) {}
