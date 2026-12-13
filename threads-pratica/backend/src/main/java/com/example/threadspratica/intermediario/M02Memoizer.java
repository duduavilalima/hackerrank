package com.example.threadspratica.intermediario;

import java.util.function.Function;

/**
 * M02 — Memoizer concorrente (ConcurrentHashMap e FutureTask).
 *
 * <p>Cache de uma função cara ({@code compute}), seguro para várias threads.
 *
 * <ul>
 *   <li>Cada chave é calculada <b>uma única vez</b>, mesmo com várias threads pedindo a mesma chave
 *       ao mesmo tempo: as outras esperam o resultado.</li>
 *   <li>Chaves diferentes são calculadas em paralelo (nada de um lock global em volta do cálculo).</li>
 *   <li>Se {@code compute} lançar uma {@link RuntimeException}, ela é relançada como está e
 *       <b>não</b> fica em cache: a próxima chamada tenta de novo.</li>
 *   <li>{@link #size()} conta apenas resultados calculados com sucesso.</li>
 *   <li>Chave {@code null}: {@link IllegalArgumentException}.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../ENUNCIADO.md#m02--memoizer-concorrente-concurrenthashmap-e-futuretask">Enunciado M02</a>
 */
public class M02Memoizer<K, V> {

    public M02Memoizer(Function<K, V> compute) {
        throw new UnsupportedOperationException("TODO: M02");
    }

    public V get(K key) {
        throw new UnsupportedOperationException("TODO: M02");
    }

    public int size() {
        throw new UnsupportedOperationException("TODO: M02");
    }
}
