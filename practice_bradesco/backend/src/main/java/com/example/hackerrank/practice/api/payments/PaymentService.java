package com.example.hackerrank.practice.api.payments;

import org.springframework.stereotype.Service;

import com.example.hackerrank.practice.api.payments.dto.PaymentRequest;
import com.example.hackerrank.practice.api.payments.dto.PaymentResponse;

/**
 * S04 — Registro idempotente de pagamentos.
 *
 * @see <a href="../../../../../../../../../../docs/hackerrank-pratica.md#s04--idempotência-no-post--25-min">Enunciado S04</a>
 */
@Service
public class PaymentService {

    /** Quantidade de pagamentos efetivamente registrados (usado pelos testes para detectar duplicação). */
    public long count() {
        throw new UnsupportedOperationException("TODO: S04");
    }

    // TODO S04: método(s) de criação idempotente, no formato que preferir
    public PaymentResponse create(String idempotencyKey, PaymentRequest request) {
        throw new UnsupportedOperationException("TODO: S04");
    }
}
