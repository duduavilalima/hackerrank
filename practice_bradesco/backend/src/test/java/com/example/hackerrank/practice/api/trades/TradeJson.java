package com.example.hackerrank.practice.api.trades;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** Utilitário de teste: monta o JSON de um trade (snake_case), omitindo campos nulos. */
final class TradeJson {

    private TradeJson() {
    }

    static String trade(String type, Long userId, String symbol, Integer shares, Number price) {
        return trade(type, userId, symbol, shares, price, 1531522701000L);
    }

    static String trade(String type, Long userId, String symbol, Integer shares, Number price, Long timestamp) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", type);
        m.put("user_id", userId);
        m.put("symbol", symbol);
        m.put("shares", shares);
        m.put("price", price);
        m.put("timestamp", timestamp);
        return json(m);
    }

    static String json(Map<String, Object> m) {
        return m.entrySet().stream()
                .filter(e -> e.getValue() != null)
                .map(e -> "\"" + e.getKey() + "\":" + (e.getValue() instanceof String s ? "\"" + s + "\"" : e.getValue()))
                .collect(Collectors.joining(",", "{", "}"));
    }
}
