package com.yasmin.inscricao_eventos.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/** Lista completa dos membros da equipe (substitui a anterior). */
public record EquipeMembrosRequest(@NotNull(message = "Informe os membros") List<Integer> usuarioIds) {}
