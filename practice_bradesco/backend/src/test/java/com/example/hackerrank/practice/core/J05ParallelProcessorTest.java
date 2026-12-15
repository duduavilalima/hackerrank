package com.example.hackerrank.practice.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** J05 — Processamento paralelo com limite de threads. */
class J05ParallelProcessorTest {

    /** Worker lento que mede a concorrência máxima observada. */
    static final class TrackingWorker implements Function<String, Integer> {
        final AtomicInteger current = new AtomicInteger();
        final AtomicInteger max = new AtomicInteger();
        private final long sleepMillis;

        TrackingWorker(long sleepMillis) {
            this.sleepMillis = sleepMillis;
        }

        @Override
        public Integer apply(String task) {
            int now = current.incrementAndGet();
            max.accumulateAndGet(now, Math::max);
            try {
                Thread.sleep(sleepMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                current.decrementAndGet();
            }
            return task.length();
        }
    }

    private static List<String> tasks(int count) {
        return IntStream.range(0, count).mapToObj(i -> "task-" + i).collect(Collectors.toList());
    }

    private static Set<Thread> liveThreads() {
        return Thread.getAllStackTraces().keySet().stream().filter(Thread::isAlive).collect(Collectors.toSet());
    }

    /** Espera até 2 s para que as threads criadas durante a chamada morram (o pool foi encerrado). */
    private static void assertNoLeakedThreads(Set<Thread> before) throws InterruptedException {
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
        assertThat(leaked).as("threads ainda vivas: o executor foi encerrado (shutdown)?").isEmpty();
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void J05_shouldSumWorkerResults() {
            int sum = J05ParallelProcessor.processAll(Arrays.asList("a", "bb", "ccc"), String::length);
            assertThat(sum).isEqualTo(6);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void J05_emptyListReturnsZero() {
            assertThat(J05ParallelProcessor.processAll(Collections.<String>emptyList(), String::length)).isZero();
        }

        @Test
        void J05_neverRunsMoreThanFourAtOnce() {
            TrackingWorker worker = new TrackingWorker(50);
            int sum = J05ParallelProcessor.processAll(tasks(16), worker);

            assertThat(sum).isEqualTo(tasks(16).stream().mapToInt(String::length).sum());
            assertThat(worker.max.get()).as("concorrência máxima").isBetween(1, 4);
        }

        @Test
        void J05_twentyTasksOf100msFinishUnderOneSecond() {
            TrackingWorker worker = new TrackingWorker(100);

            int sum = assertTimeoutPreemptively(Duration.ofSeconds(1),
                    () -> J05ParallelProcessor.processAll(tasks(20), worker));

            assertThat(sum).isEqualTo(tasks(20).stream().mapToInt(String::length).sum());
            assertThat(worker.max.get()).as("concorrência máxima").isLessThanOrEqualTo(4);
        }

        @Test
        void J05_workerFailureIsWrappedWithOriginalCause() {
            IllegalStateException boom = new IllegalStateException("boom");
            Function<String, Integer> worker = t -> {
                if (t.equals("task-3")) {
                    throw boom;
                }
                return 1;
            };

            assertThatThrownBy(() -> J05ParallelProcessor.processAll(tasks(8), worker))
                    .isInstanceOf(TaskProcessingException.class)
                    .cause().isSameAs(boom);
        }

        @Test
        void J05_executorIsShutDownAfterSuccess() throws InterruptedException {
            Set<Thread> before = liveThreads();
            J05ParallelProcessor.processAll(tasks(8), new TrackingWorker(10));
            assertNoLeakedThreads(before);
        }

        @Test
        void J05_executorIsShutDownAfterFailure() throws InterruptedException {
            Set<Thread> before = liveThreads();
            assertThatThrownBy(() -> J05ParallelProcessor.processAll(tasks(8), t -> {
                throw new IllegalStateException("fail");
            })).isInstanceOf(TaskProcessingException.class);
            assertNoLeakedThreads(before);
        }
    }
}
