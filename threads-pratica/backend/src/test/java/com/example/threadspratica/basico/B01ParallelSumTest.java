package com.example.threadspratica.basico;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.Random;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** B01 — Soma paralela (Thread e join). */
class B01ParallelSumTest {

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void B01_shouldSumWithSeveralThreads() {
            int[] values = IntStream.rangeClosed(1, 10).toArray();
            assertThat(B01ParallelSum.parallelSum(values, 3)).isEqualTo(55L);
        }

        @Test
        void B01_shouldSumWithOneThread() {
            assertThat(B01ParallelSum.parallelSum(new int[] {4, -2, 8}, 1)).isEqualTo(10L);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void B01_emptyArrayReturnsZero() {
            assertThat(B01ParallelSum.parallelSum(new int[0], 4)).isZero();
        }

        @Test
        void B01_moreThreadsThanElementsIsAllowed() {
            assertThat(B01ParallelSum.parallelSum(new int[] {5, 7}, 8)).isEqualTo(12L);
        }

        @Test
        void B01_nonPositiveThreadsIsRejected() {
            assertThatThrownBy(() -> B01ParallelSum.parallelSum(new int[] {1}, 0))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> B01ParallelSum.parallelSum(new int[] {1}, -1))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void B01_nullArrayIsRejected() {
            assertThatThrownBy(() -> B01ParallelSum.parallelSum(null, 2))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void B01_sumDoesNotOverflowInt() {
            int[] values = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
            assertThat(B01ParallelSum.parallelSum(values, 2)).isEqualTo(4L * Integer.MAX_VALUE);
        }

        @Test
        void B01_tenMillionElementsUnderTwoSeconds() {
            Random random = new Random(42);
            int[] values = new int[10_000_000];
            long expected = 0;
            for (int i = 0; i < values.length; i++) {
                values[i] = random.nextInt(2_000_001) - 1_000_000;
                expected += values[i];
            }

            long sum = assertTimeoutPreemptively(Duration.ofSeconds(2),
                    () -> B01ParallelSum.parallelSum(values, 8));

            assertThat(sum).isEqualTo(expected);
        }
    }
}
