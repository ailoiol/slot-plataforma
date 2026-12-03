package com.yasmin.inscricao_eventos.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "Informe o email") String email,
    @NotBlank(message = "Informe a senha") String senha
) {}
