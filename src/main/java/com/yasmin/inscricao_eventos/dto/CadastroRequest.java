package com.yasmin.inscricao_eventos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroRequest(
    @NotBlank(message = "Informe o nome completo")
    @Size(max = 150, message = "Nome muito longo")
    @Pattern(regexp = "^[A-Za-zÀ-ÿ]+ [A-Za-zÀ-ÿ]+.*$", message = "Informe nome e sobrenome")
    String nome,
    @NotBlank(message = "Informe o CPF") String cpf,
    @NotBlank(message = "Informe o telefone") String telefone,
    @NotBlank(message = "Informe o email") @Email(message = "Email inválido") @Size(max = 150) String email,
    @NotBlank(message = "Informe a senha") @Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres") String senha
) {}
