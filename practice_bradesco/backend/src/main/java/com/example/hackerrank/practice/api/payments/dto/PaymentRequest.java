package com.example.hackerrank.practice.api.payments.dto;

import java.math.BigDecimal;

/**
 * S04 — Corpo do {@code POST /payments}.
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s04--idempotência-no-post--25-min">Enunciado S04</a>
 */
public record PaymentRequest(
        // TODO S04: validação
        BigDecimal amount,
        // TODO S04: validação
        String currency,
        String description) {
}
