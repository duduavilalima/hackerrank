package com.example.hackerrank.practice.core;

/**
 * J04 — Versão segura do {@link UnsafeCounter}: o {@code count++} (ler-somar-gravar) roda sob o
 * monitor da instância, então nenhuma thread perde incremento. {@code get()} também é
 * {@code synchronized} para garantir visibilidade (happens-before) do último valor gravado.
 *
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j04--contador-thread-safe-concorrência--10-min">Enunciado J04</a>
 */
public class SafeCounter implements Counter {

    private int count;

    @Override
    public synchronized void increment() {
        count++;
    }

    @Override
    public synchronized int get() {
        return count;
    }
}
