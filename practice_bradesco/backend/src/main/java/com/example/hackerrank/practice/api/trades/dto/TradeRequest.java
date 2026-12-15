package com.example.hackerrank.practice.api.trades.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

/**
 * S01 — Corpo do {@code POST /trades} (JSON em snake_case: {@code user_id}).
 *
 * <p>O {@code id} não faz parte da entrada: se vier no POST, é ignorado.
 *
 * <p>Regras que devem gerar 400:
 * <ul>
 *   <li>{@code type} ∈ {{@code buy}, {@code sell}}</li>
 *   <li>{@code shares} entre 1 e 100</li>
 *   <li>{@code price > 0}</li>
 *   <li>{@code symbol} não vazio</li>
 *   <li>{@code user_id} obrigatório</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s01--trades-api--45-min">Enunciado S01</a>
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record TradeRequest(
        @NotNull(message = "type is required")
        @Pattern(regexp = "buy|sell", message = "type must be 'buy' or 'sell'")
        String type,

        @NotNull(message = "user_id is required")
        Long userId,

        @NotBlank(message = "symbol must not be blank")
        String symbol,

        @NotNull(message = "shares is required")
        @Min(value = 1, message = "shares must be between 1 and 100")
        @Max(value = 100, message = "shares must be between 1 and 100")
        Integer shares,

        @NotNull(message = "price is required")
        @Positive(message = "price must be greater than 0")
        BigDecimal price,

        Long timestamp) {
}
