package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.TipoNota;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotaRequest(
    @NotNull(message = "Informe se é tarefa ou ideia") TipoNota tipo,
    @NotBlank(message = "Escreva o texto") @Size(max = 2000, message = "Texto muito longo") String texto,
    Boolean concluida
) {}
