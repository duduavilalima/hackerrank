package com.example.hackerrank.practice.core;

/**
 * J04 — Contador thread-safe usando {@code synchronized}.
 *
 * <p>Com 8 threads × 10.000 incrementos, {@code get()} deve ser 80000, de forma estável.
 * Usa um lock privado (em vez de {@code this}) para que código externo não consiga
 * sincronizar no mesmo monitor e causar contenção ou deadlock.
 *
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j04--contador-thread-safe-concorrência--10-min">Enunciado J04</a>
 */
public class SynchronizedCounter implements Counter {

    private final Object lock = new Object();
    private int count;

    @Override
    public void increment() {
        synchronized (lock) {
            count++;
        }
    }

    @Override
    public int get() {
        synchronized (lock) {
            return count;
        }
    }
}
