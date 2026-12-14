package com.example.threadspratica.intermediario;

import static com.example.threadspratica.support.ThreadTestSupport.runConcurrently;
import static com.example.threadspratica.support.ThreadTestSupport.sleep;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** M02 — Memoizer concorrente (ConcurrentHashMap e FutureTask). */
class M02MemoizerTest {

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void M02_shouldReturnComputedValue() {
            M02Memoizer<String, Integer> memo = new M02Memoizer<>(String::length);
            assertThat(memo.get("thread")).isEqualTo(6);
        }

        @Test
        void M02_shouldNotRecomputeCachedKey() {
            AtomicInteger calls = new AtomicInteger();
            M02Memoizer<String, Integer> memo = new M02Memoizer<>(k -> {
                calls.incrementAndGet();
                return k.length();
            });

            memo.get("abc");
            memo.get("abc");

            assertThat(calls).hasValue(1);
            assertThat(memo.size()).isEqualTo(1);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void M02_nullKeyIsRejected() {
            M02Memoizer<String, Integer> memo = new M02Memoizer<>(String::length);
            assertThatThrownBy(() -> memo.get(null)).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void M02_sameKeyIsComputedOnceUnderContention() throws InterruptedException {
            AtomicInteger calls = new AtomicInteger();
            M02Memoizer<String, Object> memo = new M02Memoizer<>(k -> {
                calls.incrementAndGet();
                sleep(100);
                return new Object();
            });
            Set<Object> seen = ConcurrentHashMap.newKeySet();

            runConcurrently(16, () -> seen.add(memo.get("hot")));

            assertThat(calls).as("cálculos da mesma chave").hasValue(1);
            assertThat(seen).as("todas as threads recebem o mesmo objeto").hasSize(1);
        }

        @Test
        void M02_distinctKeysAreComputedInParallel() {
            AtomicInteger next = new AtomicInteger();
            M02Memoizer<Integer, Integer> memo = new M02Memoizer<>(k -> {
                sleep(200);
                return k * 10;
            });
            // 4 chaves de 200 ms: ~200 ms em paralelo, 800 ms com lock global
            assertTimeoutPreemptively(Duration.ofMillis(600),
                    () -> runConcurrently(4, () -> memo.get(next.getAndIncrement())));
            assertThat(memo.size()).isEqualTo(4);
        }

        @Test
        void M02_failuresAreRethrownAndNotCached() {
            AtomicInteger calls = new AtomicInteger();
            IllegalStateException boom = new IllegalStateException("boom");
            M02Memoizer<String, Integer> memo = new M02Memoizer<>(k -> {
                if (calls.incrementAndGet() == 1) {
                    throw boom;
                }
                return 42;
            });

            assertThatThrownBy(() -> memo.get("k")).isSameAs(boom);
            assertThat(memo.size()).isZero();
            assertThat(memo.get("k")).isEqualTo(42);
            assertThat(calls).hasValue(2);
            assertThat(memo.size()).isEqualTo(1);
        }

        @Test
        void M02_highVolumeReadsAreFast() {
            AtomicInteger calls = new AtomicInteger();
            M02Memoizer<Integer, Integer> memo = new M02Memoizer<>(k -> {
                calls.incrementAndGet();
                return k * k;
            });

            assertTimeoutPreemptively(Duration.ofSeconds(1), () -> runConcurrently(4, () -> {
                for (int i = 0; i < 100_000; i++) {
                    int key = i % 1_000;
                    if (memo.get(key) != key * key) {
                        throw new AssertionError("valor errado para " + key);
                    }
                }
            }));
            assertThat(calls).as("um cálculo por chave").hasValue(1_000);
        }
    }
}
