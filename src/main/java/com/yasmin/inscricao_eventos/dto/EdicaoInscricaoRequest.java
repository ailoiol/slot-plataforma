package com.yasmin.inscricao_eventos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Correção dos dados de um inscrito pela administração do evento. */
public record EdicaoInscricaoRequest(
    @NotBlank(message = "Informe o nome do participante") @Size(max = 150) String nomeParticipante,
    @NotBlank(message = "Informe o CPF do participante") String cpfParticipante,
    String telefoneParticipante,
    @Valid List<InscricaoRequest.Resposta> respostas
) {}
