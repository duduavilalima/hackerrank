package com.example.hackerrank.practice.core;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * J04 — Contador thread-safe usando {@code java.util.concurrent.atomic}.
 *
 * <p>{@link AtomicInteger#incrementAndGet()} faz o incremento com CAS, sem bloquear threads.
 *
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j04--contador-thread-safe-concorrência--10-min">Enunciado J04</a>
 */
public class AtomicCounter implements Counter {

    private final AtomicInteger count = new AtomicInteger();

    @Override
    public void increment() {
        count.incrementAndGet();
    }

    @Override
    public int get() {
        return count.get();
    }
}
