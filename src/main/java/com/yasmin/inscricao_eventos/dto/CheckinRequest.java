package com.yasmin.inscricao_eventos.dto;

import java.util.UUID;

/** Pelo QR Code (codigo) ou pela busca manual (inscricaoId). Um dos dois. */
public record CheckinRequest(UUID codigo, Integer inscricaoId) {}
