package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.PapelUsuario;
import jakarta.validation.constraints.NotNull;

public record PapelRequest(@NotNull(message = "Informe o papel") PapelUsuario papel) {}
