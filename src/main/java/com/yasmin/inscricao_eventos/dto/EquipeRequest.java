package com.yasmin.inscricao_eventos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EquipeRequest(
    @NotBlank(message = "Informe o nome da equipe") @Size(max = 80, message = "Nome muito longo") String nome,
    @Size(max = 1000, message = "Descrição muito longa") String descricao
) {}
