package com.example.hackerrank.practice.core;

/**
 * J03 (extra) — Exceção não verificada usada por {@link J03Calculator#powerStrict(int, int)}.
 *
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j03--calculadora-com-exceções-tratamento-de-exceções--10-min">Enunciado J03</a>
 */
public class InvalidPowerArgumentException extends RuntimeException {

    public InvalidPowerArgumentException(String message) {
        super(message);
    }
}
