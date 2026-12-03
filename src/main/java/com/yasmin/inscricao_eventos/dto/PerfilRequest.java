package com.yasmin.inscricao_eventos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Dados que o próprio usuário pode alterar. Senha em branco mantém a atual. */
public record PerfilRequest(
    @NotBlank(message = "Informe o nome completo")
    @Size(max = 150)
    @Pattern(regexp = "^[A-Za-zÀ-ÿ]+ [A-Za-zÀ-ÿ]+.*$", message = "Informe nome e sobrenome")
    String nome,
    @NotBlank(message = "Informe o telefone") String telefone,
    @Size(max = 72) String novaSenha,
    String senhaAtual
) {}
