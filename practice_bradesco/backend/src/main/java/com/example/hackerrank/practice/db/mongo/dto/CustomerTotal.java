package com.example.hackerrank.practice.db.mongo.dto;

/**
 * D06 — Total pago por cliente.
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#d06--mongodb-pipeline-de-agregação--15-min">Enunciado D06</a>
 */
public record CustomerTotal(String customerId, double total) {
}
