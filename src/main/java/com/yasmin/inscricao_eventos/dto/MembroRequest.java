package com.yasmin.inscricao_eventos.dto;

import com.yasmin.inscricao_eventos.model.PapelMembro;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MembroRequest(
    @NotBlank(message = "Informe o email da pessoa") @Email(message = "Email inválido") String email,
    @NotNull(message = "Informe o papel") PapelMembro papel
) {}
