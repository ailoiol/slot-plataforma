package com.yasmin.inscricao_eventos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriterioRequest(
    @NotBlank(message = "Escreva a pergunta") @Size(max = 100, message = "Pergunta muito longa (máx. 100 caracteres)") String campo,
    boolean obrigatorio
) {}
