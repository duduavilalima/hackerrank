package com.example.hackerrank.practice.core;

/**
 * J04 — Contador <strong>propositalmente quebrado</strong>: {@code count++} não é atômico.
 * Faz parte do enunciado (pronto, não altere).
 *
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j04--contador-thread-safe-concorrência--10-min">Enunciado J04</a>
 */
public class UnsafeCounter implements Counter {

    private int count;

    @Override
    public void increment() {
        count++;
    }

    @Override
    public int get() {
        return count;
    }
}
