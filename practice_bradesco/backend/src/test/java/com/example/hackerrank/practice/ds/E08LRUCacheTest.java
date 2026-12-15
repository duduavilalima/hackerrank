package com.example.hackerrank.practice.ds;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.Random;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** E08 — Cache LRU com get/put O(1). */
class E08LRUCacheTest {

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void E08_shouldEvictLeastRecentlyUsed() {
            E08LRUCache cache = new E08LRUCache(2);
            cache.put(1, 1);
            cache.put(2, 2);
            assertThat(cache.get(1)).isEqualTo(1);
            cache.put(3, 3); // remove 2
            assertThat(cache.get(2)).isEqualTo(-1);
            cache.put(4, 4); // remove 1
            assertThat(cache.get(1)).isEqualTo(-1);
            assertThat(cache.get(3)).isEqualTo(3);
            assertThat(cache.get(4)).isEqualTo(4);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void E08_missingKeyReturnsMinusOne() {
            assertThat(new E08LRUCache(3).get(42)).isEqualTo(-1);
        }

        @Test
        void E08_capacityOneKeepsOnlyLast() {
            E08LRUCache cache = new E08LRUCache(1);
            cache.put(1, 10);
            cache.put(2, 20);
            assertThat(cache.get(1)).isEqualTo(-1);
            assertThat(cache.get(2)).isEqualTo(20);
        }

        @Test
        void E08_updatingExistingKeyRefreshesRecencyWithoutGrowing() {
            E08LRUCache cache = new E08LRUCache(2);
            cache.put(1, 1);
            cache.put(2, 2);
            cache.put(1, 100); // atualiza: 1 vira o mais recente
            cache.put(3, 3);   // remove 2
            assertThat(cache.get(1)).isEqualTo(100);
            assertThat(cache.get(2)).isEqualTo(-1);
            assertThat(cache.get(3)).isEqualTo(3);
        }

        @Test
        void E08_getRefreshesRecency() {
            E08LRUCache cache = new E08LRUCache(2);
            cache.put(1, 1);
            cache.put(2, 2);
            cache.get(1);
            cache.put(3, 3); // remove 2, não 1
            assertThat(cache.get(1)).isEqualTo(1);
            assertThat(cache.get(2)).isEqualTo(-1);
        }

        @Test
        void E08_negativeAndExtremeKeysAndValues() {
            E08LRUCache cache = new E08LRUCache(3);
            cache.put(-1, -100);
            cache.put(Integer.MIN_VALUE, Integer.MAX_VALUE);
            cache.put(Integer.MAX_VALUE, Integer.MIN_VALUE);
            assertThat(cache.get(-1)).isEqualTo(-100);
            assertThat(cache.get(Integer.MIN_VALUE)).isEqualTo(Integer.MAX_VALUE);
            assertThat(cache.get(Integer.MAX_VALUE)).isEqualTo(Integer.MIN_VALUE);
        }

        @Test
        void E08_millionOperationsRunInConstantTimeEach() {
            int capacity = 100_000;
            int n = 1_000_000;
            Random random = new Random(13);
            E08LRUCache cache = assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
                E08LRUCache c = new E08LRUCache(capacity);
                for (int i = 0; i < n; i++) {
                    c.put(i, i * 2);
                    if ((i & 3) == 0) {
                        // lê uma chave recente (ainda no cache): a leitura também mexe na recência
                        int key = i - random.nextInt(Math.min(i + 1, capacity / 2));
                        if (c.get(key) != key * 2) {
                            throw new AssertionError("get(" + key + ") deveria ser " + key * 2);
                        }
                    }
                }
                return c;
            });

            // as últimas chaves inseridas continuam no cache; as primeiras foram removidas
            assertThat(cache.get(n - 1)).isEqualTo((n - 1) * 2);
            assertThat(cache.get(0)).isEqualTo(-1);
        }
    }
}
