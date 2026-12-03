package com.yasmin.inscricao_eventos.dto;

/**
 * Filtros da planilha de inscritos, vindos da query string.
 * busca: nome do participante, nome/email do responsável ou trecho do CPF.
 * status: ativa | cancelada (vazio = todas). ordenar: nome | cpf | criadoEm | status.
 */
public record FiltroInscritos(String busca, String status, String ordenar, String direcao) {}
