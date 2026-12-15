package com.example.hackerrank.practice.ds;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.Random;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** E04 — Lower bound em array ordenado (O(log n)). */
class E04LowerBoundTest {

    private static final int[] SAMPLE = {1, 2, 4, 4, 5};

    @Nested
    @Tag("visible")
    class Visible {

        @ParameterizedTest
        @CsvSource({"4,2", "3,2", "1,0", "5,4"})
        void E04_shouldFindFirstPositionNotLessThanX(int x, int expected) {
            assertThat(E04LowerBound.lowerBound(SAMPLE, x)).isEqualTo(expected);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void E04_emptyArrayReturnsZero() {
            assertThat(E04LowerBound.lowerBound(new int[0], 7)).isZero();
        }

        @Test
        void E04_singleElement() {
            assertThat(E04LowerBound.lowerBound(new int[] {5}, 4)).isZero();
            assertThat(E04LowerBound.lowerBound(new int[] {5}, 5)).isZero();
            assertThat(E04LowerBound.lowerBound(new int[] {5}, 6)).isEqualTo(1);
        }

        @Test
        void E04_xGreaterThanAllReturnsLength() {
            assertThat(E04LowerBound.lowerBound(SAMPLE, 6)).isEqualTo(SAMPLE.length);
        }

        @Test
        void E04_xSmallerThanAllReturnsZero() {
            assertThat(E04LowerBound.lowerBound(SAMPLE, -100)).isZero();
        }

        @Test
        void E04_allDuplicatesReturnsFirstIndex() {
            int[] a = {7, 7, 7, 7, 7, 7};
            assertThat(E04LowerBound.lowerBound(a, 7)).isZero();
            assertThat(E04LowerBound.lowerBound(a, 8)).isEqualTo(6);
        }

        @Test
        void E04_negativeValues() {
            int[] a = {-10, -5, -5, 0, 3};
            assertThat(E04LowerBound.lowerBound(a, -5)).isEqualTo(1);
            assertThat(E04LowerBound.lowerBound(a, -4)).isEqualTo(3);
        }

        @Test
        void E04_extremeValues() {
            int[] a = {Integer.MIN_VALUE, -1, 0, Integer.MAX_VALUE};
            assertThat(E04LowerBound.lowerBound(a, Integer.MIN_VALUE)).isZero();
            assertThat(E04LowerBound.lowerBound(a, Integer.MAX_VALUE)).isEqualTo(3);
            assertThat(E04LowerBound.lowerBound(a, 1)).isEqualTo(3);
        }

        @Test
        void E04_manyQueriesOnLargeArrayRunInLogTime() {
            // a[i] = 2i → lowerBound(x) = ceil(x / 2), limitado a n
            int n = 1_000_000;
            int[] a = new int[n];
            for (int i = 0; i < n; i++) {
                a[i] = 2 * i;
            }
            Random random = new Random(11);
            int[] queries = new int[1_000_000];
            for (int q = 0; q < queries.length; q++) {
                queries[q] = random.nextInt(2 * n + 10);
            }

            assertTimeoutPreemptively(Duration.ofSeconds(1), () -> {
                for (int x : queries) {
                    int expected = Math.min(n, (x + 1) / 2);
                    int got = E04LowerBound.lowerBound(a, x);
                    if (got != expected) {
                        throw new AssertionError("lowerBound(a, " + x + ") = " + got + ", esperado " + expected);
                    }
                }
            });
        }
    }
}
