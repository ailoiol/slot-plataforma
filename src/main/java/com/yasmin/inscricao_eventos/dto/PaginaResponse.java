package com.yasmin.inscricao_eventos.dto;

import java.util.List;

public record PaginaResponse<T>(List<T> itens, long total, int pagina, int tamanho, int totalPaginas) {}
