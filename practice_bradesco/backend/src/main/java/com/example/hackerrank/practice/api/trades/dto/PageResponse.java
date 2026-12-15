package com.example.hackerrank.practice.api.trades.dto;

import java.util.List;

/**
 * S03 — Página de resultados de {@code GET /trades/page}.
 *
 * <p>Atenção: o contrato usa <strong>camelCase</strong> aqui ({@code totalElements},
 * {@code totalPages}), por isso este record não usa {@code @JsonNaming}.
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s03--paginação-e-ordenação--20-min">Enunciado S03</a>
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
