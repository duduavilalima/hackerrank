package com.example.hackerrank.practice.core;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.function.Supplier;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** J04 — Contador thread-safe. */
class J04CounterTest {

    private static final int THREADS = 8;
    private static final int INCREMENTS = 10_000;

    /** Dispara 8 threads × 10.000 incrementos ao mesmo tempo e devolve o valor final. */
    static int hammer(Counter counter) throws InterruptedException {
        CountDownLatch start = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < THREADS; t++) {
            Thread thread = new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                for (int i = 0; i < INCREMENTS; i++) {
                    counter.increment();
                }
            });
            threads.add(thread);
            thread.start();
        }
        start.countDown();
        for (Thread thread : threads) {
            thread.join();
        }
        return counter.get();
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void J04_synchronizedCounterCountsSingleThread() {
            Counter c = new SynchronizedCounter();
            c.increment();
            c.increment();
            c.increment();
            assertThat(c.get()).isEqualTo(3);
        }

        @Test
        void J04_atomicCounterCountsSingleThread() {
            Counter c = new AtomicCounter();
            c.increment();
            c.increment();
            assertThat(c.get()).isEqualTo(2);
        }

        @Test
        void J04_newCountersStartAtZero() {
            assertThat(new SynchronizedCounter().get()).isZero();
            assertThat(new AtomicCounter().get()).isZero();
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @RepeatedTest(20)
        void J04_synchronizedCounterIsThreadSafe() throws InterruptedException {
            assertThat(hammer(new SynchronizedCounter())).isEqualTo(THREADS * INCREMENTS);
        }

        @RepeatedTest(20)
        void J04_safeCounterIsThreadSafe() throws InterruptedException {
            assertThat(hammer(new SafeCounter())).isEqualTo(THREADS * INCREMENTS);
        }

        @RepeatedTest(20)
        void J04_atomicCounterIsThreadSafe() throws InterruptedException {
            assertThat(hammer(new AtomicCounter())).isEqualTo(THREADS * INCREMENTS);
        }

        @Test
        @Disabled("Documentação: UnsafeCounter PODE falhar. count++ é ler-somar-gravar, e duas threads "
                + "podem ler o mesmo valor e perder um incremento. Como o resultado depende do escalonamento, "
                + "o teste não é determinístico e por isso fica desabilitado. Habilite para ver a falha "
                + "(em geral o valor fica bem abaixo de 80000).")
        void J04_unsafeCounterMayLoseIncrements() throws InterruptedException {
            assertThat(hammer(new UnsafeCounter())).isEqualTo(THREADS * INCREMENTS);
        }

        @Test
        void J04_bothImplementationsShareCounterInterface() {
            List<Supplier<Counter>> impls = Arrays.<Supplier<Counter>>asList(SynchronizedCounter::new, AtomicCounter::new);
            for (Supplier<Counter> impl : impls) {
                Counter c = impl.get();
                c.increment();
                assertThat(c.get()).isEqualTo(1);
            }
        }
    }
}
