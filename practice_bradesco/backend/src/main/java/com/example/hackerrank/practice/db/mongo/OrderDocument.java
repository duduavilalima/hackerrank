package com.example.hackerrank.practice.db.mongo;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * D06 — Documento da coleção {@code orders}. Faz parte do enunciado (pronto).
 *
 * <pre>{ customerId, status, amount, items: [{ sku, qty }] }</pre>
 *
 * <p>{@code amount} é {@code double} para ser gravado como número no MongoDB
 * ({@code BigDecimal} viraria string por padrão).
 *
 * @see <a href="../../../../../../../../../../docs/hackerrank-pratica.md#d06--mongodb-pipeline-de-agregação--15-min">Enunciado D06</a>
 */
@Document("orders")
public record OrderDocument(
        @Id String id,
        String customerId,
        String status,
        double amount,
        List<OrderItem> items) {
}
