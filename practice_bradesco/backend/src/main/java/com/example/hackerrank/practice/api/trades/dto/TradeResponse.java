package com.example.hackerrank.practice.api.trades.dto;

import java.math.BigDecimal;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

/**
 * S01 — Representação de um trade na resposta (JSON em snake_case).
 *
 * <pre>{ "id": 1, "type": "buy", "user_id": 23, "symbol": "ABX", "shares": 30, "price": 134, "timestamp": 1531522701000 }</pre>
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s01--trades-api--45-min">Enunciado S01</a>
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record TradeResponse(
        Long id,
        String type,
        Long userId,
        String symbol,
        Integer shares,
        BigDecimal price,
        Long timestamp) {
}
