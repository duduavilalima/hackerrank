package com.example.hackerrank.practice.core;

/**
 * J03 — Calculadora com exceções (Tratamento de exceções) · 10 min.
 *
 * <ul>
 *   <li>{@code n < 0} ou {@code p < 0} → {@code Exception("n or p should not be negative.")}</li>
 *   <li>{@code n == 0 && p == 0} → {@code Exception("n and p should not be zero.")}</li>
 *   <li>Caso contrário, retorna nᵖ. As mensagens são comparadas caractere a caractere.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j03--calculadora-com-exceções-tratamento-de-exceções--10-min">Enunciado J03</a>
 */
public class J03Calculator {

    public long power(int n, int p) throws Exception {
        if (n < 0 || p < 0)
            throw new Exception("n or p should not be negative.");

        if (n == 0 && p == 0)
            throw new Exception("n and p should not be zero.");

        return (long) Math.pow(n, p);
    }

    /** Extra: mesmas regras de {@link #power}, mas lança {@link InvalidPowerArgumentException}. */
    public long powerStrict(int n, int p) {
        if (n < 0 || p < 0)
            throw new InvalidPowerArgumentException("n or p should not be negative.");

        if (n == 0 && p == 0)
            throw new InvalidPowerArgumentException("n and p should not be zero.");

        return (long) Math.pow(n, p);
    }
}
