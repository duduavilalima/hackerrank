package com.example.threadspratica.iniciante;

import static com.example.threadspratica.support.ThreadTestSupport.assertNoLeakedThreads;
import static com.example.threadspratica.support.ThreadTestSupport.liveThreads;
import static com.example.threadspratica.support.ThreadTestSupport.sleep;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.example.threadspratica.support.ThreadTestSupport.ConcurrencyProbe;

/** I01 — Tarefas em pool com resultados em ordem (ExecutorService e Future). */
class I01TaskRunnerTest {

    private static List<Callable<Integer>> probedTasks(int count, ConcurrencyProbe probe, long millis) {
        return IntStream.range(0, count)
                .<Callable<Integer>>mapToObj(i -> () -> {
                    probe.work(millis);
                    return i;
                })
                .collect(Collectors.toList());
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void I01_shouldReturnResultsOfAllTasks() {
            List<Callable<String>> tasks = List.of(() -> "a", () -> "b", () -> "c");
            assertThat(I01TaskRunner.runAll(tasks, 2)).containsExactly("a", "b", "c");
        }

        @Test
        void I01_shouldKeepInputOrderEvenWhenTasksFinishOutOfOrder() {
            List<Callable<Integer>> tasks = List.of(
                    () -> { sleep(150); return 1; },
                    () -> { sleep(10); return 2; },
                    () -> { sleep(80); return 3; });

            assertThat(I01TaskRunner.runAll(tasks, 3)).containsExactly(1, 2, 3);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void I01_emptyListReturnsEmptyList() {
            assertThat(I01TaskRunner.runAll(List.<Callable<Integer>>of(), 2)).isEmpty();
        }

        @Test
        void I01_nonPositivePoolSizeIsRejected() {
            assertThatThrownBy(() -> I01TaskRunner.runAll(List.<Callable<Integer>>of(() -> 1), 0))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void I01_neverRunsMoreThanPoolSizeAtOnce() {
            ConcurrencyProbe probe = new ConcurrencyProbe();
            List<Integer> results = I01TaskRunner.runAll(probedTasks(12, probe, 50), 3);

            assertThat(results).containsExactlyElementsOf(IntStream.range(0, 12).boxed().toList());
            assertThat(probe.max()).as("concorrência máxima").isBetween(2, 3);
        }

        @Test
        void I01_tasksRunInParallel() {
            ConcurrencyProbe probe = new ConcurrencyProbe();
            // 10 tarefas de 100 ms com 5 threads: ~200 ms em paralelo, 1 s em série
            assertTimeoutPreemptively(Duration.ofMillis(700),
                    () -> I01TaskRunner.runAll(probedTasks(10, probe, 100), 5));
        }

        @Test
        void I01_failureIsWrappedWithOriginalCause() {
            IOException boom = new IOException("boom");
            List<Callable<Integer>> tasks = List.of(() -> 1, () -> { throw boom; }, () -> 3);

            assertThatThrownBy(() -> I01TaskRunner.runAll(tasks, 2))
                    .isInstanceOf(TaskFailedException.class)
                    .cause().isSameAs(boom);
        }

        @Test
        void I01_executorIsShutDownAfterSuccess() throws InterruptedException {
            Set<Thread> before = liveThreads();
            I01TaskRunner.runAll(probedTasks(6, new ConcurrencyProbe(), 10), 3);
            assertNoLeakedThreads(before);
        }

        @Test
        void I01_executorIsShutDownAfterFailure() throws InterruptedException {
            Set<Thread> before = liveThreads();
            List<Callable<Integer>> tasks = List.of(() -> { throw new IllegalStateException("x"); }, () -> 2);
            assertThatThrownBy(() -> I01TaskRunner.runAll(tasks, 2)).isInstanceOf(TaskFailedException.class);
            assertNoLeakedThreads(before);
        }
    }
}
