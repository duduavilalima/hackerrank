package com.example.hackerrank.practice.api.trades.exception;

/**
 * S01/S02 — Trade inexistente. Vira 404 em formato ProblemDetail, com a extensão
 * {@code message = "Trade not found"} exigida pelo S01.
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s01--trades-api--45-min">Enunciado S01</a>
 */
public class TradeNotFoundException extends RuntimeException {

    private final Long id;

    public TradeNotFoundException(Long id) {
        super("Trade not found");
        this.id = id;
    }

    /** Id procurado, usado no {@code detail} do ProblemDetail. */
    public Long getId() {
        return id;
    }
}
