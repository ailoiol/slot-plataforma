package com.yasmin.inscricao_eventos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record InscricaoRequest(
    @NotBlank(message = "Informe o nome do participante") @Size(max = 150, message = "Nome muito longo") String nomeParticipante,
    @NotBlank(message = "Informe o CPF do participante") String cpfParticipante,
    String telefoneParticipante,
    @Valid List<Resposta> respostas
) {
    public record Resposta(
        @NotNull(message = "Pergunta não informada") Integer criterioId,
        @Size(max = 255, message = "Resposta muito longa (máx. 255 caracteres)") String valor
    ) {}
}
