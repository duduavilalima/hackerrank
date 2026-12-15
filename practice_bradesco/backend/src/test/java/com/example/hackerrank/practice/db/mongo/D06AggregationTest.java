package com.example.hackerrank.practice.db.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import com.example.hackerrank.practice.db.mongo.dto.CustomerTotal;
import com.example.hackerrank.practice.db.mongo.dto.SkuQuantity;

/**
 * D06 — Pipelines de agregação com MongoDB real (Testcontainers {@code mongo:7}).
 * Sem Docker, a classe é pulada ({@code disabledWithoutDocker = true}) e o build não falha.
 *
 * <p>Seed (PAID): c6=600, c2=500, c1=350, c4=300, c5=200, c3=100, c8=90. Pedidos PENDING/CANCELLED
 * com valores altos (c2, c3, c7) não podem contar.
 */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class D06AggregationTest {

    @Container
    @ServiceConnection
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7");

    @Autowired
    MongoTemplate mongoTemplate;

    @Autowired
    MongoOrderAggregations aggregations;

    static OrderDocument order(String id, String customer, String status, double amount, OrderItem... items) {
        return new OrderDocument(id, customer, status, amount, List.of(items));
    }

    static OrderItem item(String sku, int qty) {
        return new OrderItem(sku, qty);
    }

    @BeforeEach
    void seed() {
        mongoTemplate.dropCollection(OrderDocument.class);
        mongoTemplate.insertAll(List.of(
                order("o1", "c1", "PAID", 100, item("A", 2), item("B", 1)),
                order("o2", "c1", "PAID", 250, item("A", 1), item("C", 3)),
                order("o3", "c2", "PAID", 500, item("B", 2)),
                order("o4", "c2", "PENDING", 10_000, item("A", 5)),
                order("o5", "c3", "PAID", 50, item("D", 1)),
                order("o6", "c3", "PAID", 50, item("D", 1), item("A", 1)),
                order("o7", "c3", "CANCELLED", 9_999, item("C", 4)),
                order("o8", "c4", "PAID", 300, item("B", 1), item("C", 1), item("D", 1)),
                order("o9", "c5", "PAID", 120, item("E", 10)),
                order("o10", "c5", "PAID", 80, item("A", 1)),
                order("o11", "c6", "PAID", 600, item("B", 3), item("A", 1)),
                order("o12", "c7", "CANCELLED", 5_000, item("E", 1)),
                order("o13", "c8", "PAID", 90, item("F", 2))));
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void D06_top5CustomersByPaidAmount() {
            assertThat(aggregations.top5CustomersByPaidAmount()).containsExactly(
                    new CustomerTotal("c6", 600), new CustomerTotal("c2", 500), new CustomerTotal("c1", 350),
                    new CustomerTotal("c4", 300), new CustomerTotal("c5", 200));
        }

        @Test
        void D06_totalQuantityBySku() {
            assertThat(aggregations.totalQuantityBySku()).containsExactly(
                    new SkuQuantity("A", 11), new SkuQuantity("E", 11), new SkuQuantity("C", 8),
                    new SkuQuantity("B", 7), new SkuQuantity("D", 3), new SkuQuantity("F", 2));
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void D06_topCustomersIgnoreNonPaidOrders() {
            List<CustomerTotal> top = aggregations.top5CustomersByPaidAmount();
            assertThat(top).extracting(CustomerTotal::customerId).doesNotContain("c7");
            assertThat(top).filteredOn(t -> t.customerId().equals("c2")).singleElement()
                    .extracting(CustomerTotal::total).isEqualTo(500.0);
        }

        @Test
        void D06_topCustomersReturnsAtMostFive() {
            assertThat(aggregations.top5CustomersByPaidAmount()).hasSize(5)
                    .extracting(CustomerTotal::customerId).doesNotContain("c3", "c8");
        }

        @Test
        void D06_skuQuantitiesSumRepeatedItemsAcrossOrders() {
            assertThat(aggregations.totalQuantityBySku())
                    .contains(new SkuQuantity("A", 11), new SkuQuantity("D", 3))
                    .extracting(SkuQuantity::sku).doesNotHaveDuplicates();
        }

        @Test
        void D06_emptyCollectionReturnsEmptyResults() {
            mongoTemplate.dropCollection(OrderDocument.class);
            assertThat(aggregations.top5CustomersByPaidAmount()).isEmpty();
            assertThat(aggregations.totalQuantityBySku()).isEmpty();
        }
    }
}
