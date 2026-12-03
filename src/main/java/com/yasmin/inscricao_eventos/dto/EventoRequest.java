package com.yasmin.inscricao_eventos.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record EventoRequest(
    @NotBlank(message = "Informe o título") @Size(max = 150, message = "Título muito longo") String titulo,
    String descricao,
    @Size(max = 120, message = "Endereço do evento muito longo")
    @Pattern(regexp = "^$|^[a-z0-9]+(-[a-z0-9]+)*$", message = "Use só letras minúsculas, números e hífens no endereço do evento")
    String slug,
    @NotNull(message = "Informe a data de início") LocalDateTime dataInicio,
    @NotNull(message = "Informe a data de término") LocalDateTime dataFim,
    @Size(max = 150) String localNome,
    @Size(max = 255) String localEndereco,
    @Size(max = 500) @Pattern(regexp = "^$|^https://.+", message = "A imagem de capa precisa ser um link https") String capaUrl,
    @Pattern(regexp = "^$|^#[0-9a-fA-F]{6}$", message = "Cor de destaque inválida: use o formato #1a2b3c")
    String corDestaque,
    LocalDateTime inscricoesInicio,
    LocalDateTime inscricoesFim,
    @NotNull(message = "Informe o total de vagas") @Positive(message = "O total de vagas deve ser maior que zero") Integer vagasTotais
) {
    @AssertTrue(message = "A data de término deve ser depois da data de início")
    public boolean isPeriodoValido() {
        return dataInicio == null || dataFim == null || !dataFim.isBefore(dataInicio);
    }

    @AssertTrue(message = "O fim das inscrições deve ser depois do início das inscrições")
    public boolean isJanelaDeInscricaoValida() {
        return inscricoesInicio == null || inscricoesFim == null || !inscricoesFim.isBefore(inscricoesInicio);
    }
}
