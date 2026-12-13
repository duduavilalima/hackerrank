package com.example.threadspratica.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/** Utilitários compartilhados pelos testes de concorrência. */
public final class ThreadTestSupport {

    private ThreadTestSupport() {
    }

    /** Mede quantas execuções estão ativas ao mesmo tempo e o máximo observado. */
    public static final class ConcurrencyProbe {
        private final AtomicInteger current = new AtomicInteger();
        private final AtomicInteger max = new AtomicInteger();

        /** Marca a entrada, dorme {@code millis} e marca a saída. */
        public void work(long millis) {
            int now = current.incrementAndGet();
            max.accumulateAndGet(now, Math::max);
            try {
                sleep(millis);
            } finally {
                current.decrementAndGet();
            }
        }

        public int max() {
            return max.get();
        }
    }

    public static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    /**
     * Roda {@code action} em {@code threads} threads que largam juntas (latch) e espera todas.
     * Falhas dentro das threads são relançadas aqui.
     */
    public static void runConcurrently(int threads, Runnable action) throws InterruptedException {
        CountDownLatch start = new CountDownLatch(1);
        List<Throwable> errors = new ArrayList<>();
        List<Thread> workers = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            Thread t = new Thread(() -> {
                try {
                    start.await();
                    action.run();
                } catch (Throwable e) {
                    synchronized (errors) {
                        errors.add(e);
                    }
                }
            }, "test-worker-" + i);
            workers.add(t);
            t.start();
        }
        start.countDown();
        for (Thread t : workers) {
            t.join();
        }
        if (!errors.isEmpty()) {
            Throwable first = errors.get(0);
            if (first instanceof RuntimeException re) {
                throw re;
            }
            if (first instanceof Error err) {
                throw err;
            }
            throw new IllegalStateException(first);
        }
    }

    public static Set<Thread> liveThreads() {
        return Thread.getAllStackTraces().keySet().stream().filter(Thread::isAlive).collect(Collectors.toSet());
    }

    /** Espera até 2 s para que as threads criadas depois de {@code before} terminem. */
    public static void assertNoLeakedThreads(Set<Thread> before) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 2_000;
        Set<Thread> leaked;
        do {
            leaked = liveThreads().stream()
                    .filter(t -> !before.contains(t))
                    .filter(t -> !t.getName().startsWith("ForkJoinPool.commonPool"))
                    .collect(Collectors.toSet());
            if (leaked.isEmpty()) {
                return;
            }
            Thread.sleep(20);
        } while (System.currentTimeMillis() < deadline);
        assertThat(leaked).as("threads ainda vivas: todas foram encerradas (join/shutdown)?").isEmpty();
    }
}
