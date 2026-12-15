package com.example.hackerrank.practice.db.mongo.dto;

/**
 * D06 — Quantidade total por SKU.
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#d06--mongodb-pipeline-de-agregação--15-min">Enunciado D06</a>
 */
public record SkuQuantity(String sku, long totalQty) {
}
