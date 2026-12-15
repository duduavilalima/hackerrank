package com.example.hackerrank.practice.api.payments;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.example.hackerrank.practice.api.payments.dto.PaymentRequest;
import com.example.hackerrank.practice.api.payments.dto.PaymentResponse;

/**
 * S04 — Idempotência no POST · 25 min.
 *
 * <p>{@code POST /payments} com o header {@code Idempotency-Key}:
 * <ul>
 *   <li>Mesma chave e mesmo corpo → mesma resposta: 201 na primeira e 200 nas repetições, sem duplicar o registro.</li>
 *   <li>Mesma chave com corpo diferente → 422.</li>
 *   <li>Header ausente → 400.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../../../docs/hackerrank-pratica.md#s04--idempotência-no-post--25-min">Enunciado S04</a>
 */
@RestController
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping("/payments")
    public ResponseEntity<PaymentResponse> create(
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody PaymentRequest request) {
        throw new UnsupportedOperationException("TODO: S04");
    }
}
