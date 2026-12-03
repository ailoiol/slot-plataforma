package com.yasmin.inscricao_eventos.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record SessaoRequest(
    @NotBlank(message = "Informe o nome da atividade") @Size(max = 150, message = "Nome muito longo") String titulo,
    String descricao,
    @NotNull(message = "Informe o horário de início") LocalDateTime inicio,
    @NotNull(message = "Informe o horário de término") LocalDateTime fim,
    @Size(max = 120, message = "Nome da sala muito longo") String local,
    @Size(max = 60, message = "Categoria muito longa") String categoria,
    @Size(max = 150, message = "Nome do responsável muito longo") String responsavel,
    @Size(max = 500, message = "Lista de palestrantes muito longa") String palestrantes,
    String observacoesInternas,
    /** true: programação interna da equipe. Só vale na criação; uma atividade não troca de lista. */
    Boolean interna
) {
    @AssertTrue(message = "O término deve ser depois do início")
    public boolean isHorarioValido() {
        return inicio == null || fim == null || fim.isAfter(inicio);
    }
}
