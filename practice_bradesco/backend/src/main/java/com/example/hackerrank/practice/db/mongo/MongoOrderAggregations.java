package com.example.hackerrank.practice.db.mongo;

import java.util.List;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import com.example.hackerrank.practice.db.mongo.dto.CustomerTotal;
import com.example.hackerrank.practice.db.mongo.dto.SkuQuantity;

/**
 * D06 — MongoDB: pipeline de agregação · 15 min.
 *
 * <p>Implemente os dois com {@link MongoTemplate} e {@code Aggregation} (Spring Data MongoDB).
 *
 * @see <a href="../../../../../../../../../../docs/hackerrank-pratica.md#d06--mongodb-pipeline-de-agregação--15-min">Enunciado D06</a>
 */
@Service
public class MongoOrderAggregations {

    private final MongoTemplate mongoTemplate;

    public MongoOrderAggregations(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    /**
     * 1. Top 5 clientes por valor pago: soma de {@code amount} só dos pedidos com
     * {@code status: "PAID"}, em ordem decrescente de total.
     */
    public List<CustomerTotal> top5CustomersByPaidAmount() {
        throw new UnsupportedOperationException("TODO: D06");
    }

    /**
     * 2. Quantidade total vendida por {@code sku}, usando {@code $unwind}, considerando todos os
     * pedidos (sem filtro de status). Ordenada pela quantidade decrescente e, em empate, pelo
     * {@code sku} crescente.
     */
    public List<SkuQuantity> totalQuantityBySku() {
        throw new UnsupportedOperationException("TODO: D06");
    }
}
