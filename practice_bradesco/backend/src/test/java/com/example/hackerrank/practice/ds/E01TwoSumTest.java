package com.example.hackerrank.practice.ds;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.Random;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** E01 — Two Sum (O(n)). Qualquer par válido i &lt; j é aceito; sem solução, array vazio. */
class E01TwoSumTest {

    static void assertValidPair(int[] a, int target, int[] result) {
        assertThat(result).as("resultado").hasSize(2);
        int i = result[0];
        int j = result[1];
        assertThat(i).as("i < j").isLessThan(j);
        assertThat(i).isBetween(0, a.length - 1);
        assertThat(j).isBetween(0, a.length - 1);
        assertThat((long) a[i] + a[j]).as("a[i] + a[j] (sem overflow)").isEqualTo(target);
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void E01_shouldFindPairInSimpleArray() {
            int[] a = {2, 7, 11, 15};
            assertValidPair(a, 9, E01TwoSum.twoSum(a, 9));
        }

        @Test
        void E01_shouldFindPairNotAtStart() {
            int[] a = {3, 2, 4};
            assertThat(E01TwoSum.twoSum(a, 6)).containsExactly(1, 2);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void E01_emptyArrayReturnsEmpty() {
            assertThat(E01TwoSum.twoSum(new int[0], 5)).isEmpty();
        }

        @Test
        void E01_singleElementReturnsEmpty() {
            assertThat(E01TwoSum.twoSum(new int[] {5}, 10)).isEmpty();
        }

        @Test
        void E01_noSolutionReturnsEmpty() {
            assertThat(E01TwoSum.twoSum(new int[] {1, 2, 3}, 100)).isEmpty();
        }

        @Test
        void E01_duplicatesCanFormThePair() {
            int[] a = {3, 3};
            assertThat(E01TwoSum.twoSum(a, 6)).containsExactly(0, 1);
        }

        @Test
        void E01_shouldNotUseSameElementTwice() {
            int[] a = {5, 1, 2};
            assertThat(E01TwoSum.twoSum(a, 10)).isEmpty();
        }

        @Test
        void E01_negativeNumbers() {
            int[] a = {-8, 4, -3, 10};
            assertValidPair(a, -11, E01TwoSum.twoSum(a, -11));
        }

        @Test
        void E01_extremeValues() {
            int[] a = {7, Integer.MIN_VALUE, 42, Integer.MAX_VALUE};
            assertValidPair(a, -1, E01TwoSum.twoSum(a, -1));
        }

        @Test
        void E01_largeInputRunsInLinearTime() {
            // 200k múltiplos de 4 + o par (1, 2) no fim: nenhum outro par soma 3 (mod 4)
            int n = 200_000;
            Random random = new Random(1);
            int[] a = new int[n];
            for (int i = 0; i < n - 2; i++) {
                a[i] = random.nextInt(250_000_000) * 4;
            }
            a[n - 2] = 1;
            a[n - 1] = 2;

            int[] result = assertTimeoutPreemptively(Duration.ofSeconds(1), () -> E01TwoSum.twoSum(a, 3));

            assertThat(result).containsExactly(n - 2, n - 1);
        }
    }
}
