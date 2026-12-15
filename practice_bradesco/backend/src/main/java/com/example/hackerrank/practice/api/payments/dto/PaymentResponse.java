package com.example.hackerrank.practice.api.payments.dto;

import java.math.BigDecimal;

/**
 * S04 — Pagamento registrado.
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s04--idempotência-no-post--25-min">Enunciado S04</a>
 */
public record PaymentResponse(
        Long id,
        BigDecimal amount,
        String currency,
        String description) {
}
