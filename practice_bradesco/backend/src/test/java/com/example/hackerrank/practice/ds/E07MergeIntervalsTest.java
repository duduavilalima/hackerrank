package com.example.hackerrank.practice.ds;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** E07 — Merge de intervalos (O(n log n)); intervalos que se tocam também são unidos. */
class E07MergeIntervalsTest {

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void E07_shouldMergeOverlappingIntervals() {
            int[][] in = {{1, 3}, {2, 6}, {8, 10}, {15, 18}};
            assertThat(E07MergeIntervals.mergeIntervals(in)).isDeepEqualTo(new int[][] {{1, 6}, {8, 10}, {15, 18}});
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void E07_emptyInputReturnsEmpty() {
            assertThat(E07MergeIntervals.mergeIntervals(new int[0][])).isEmpty();
        }

        @Test
        void E07_singleInterval() {
            assertThat(E07MergeIntervals.mergeIntervals(new int[][] {{4, 9}})).isDeepEqualTo(new int[][] {{4, 9}});
        }

        @Test
        void E07_unsortedInput() {
            int[][] in = {{8, 10}, {1, 3}, {2, 4}};
            assertThat(E07MergeIntervals.mergeIntervals(in)).isDeepEqualTo(new int[][] {{1, 4}, {8, 10}});
        }

        @Test
        void E07_touchingIntervalsAreMerged() {
            assertThat(E07MergeIntervals.mergeIntervals(new int[][] {{1, 2}, {2, 3}})).isDeepEqualTo(new int[][] {{1, 3}});
        }

        @Test
        void E07_nestedAndDuplicateIntervals() {
            int[][] in = {{1, 10}, {2, 3}, {2, 3}, {4, 5}};
            assertThat(E07MergeIntervals.mergeIntervals(in)).isDeepEqualTo(new int[][] {{1, 10}});
        }

        @Test
        void E07_negativeIntervals() {
            int[][] in = {{-5, -3}, {-4, -1}, {0, 0}};
            assertThat(E07MergeIntervals.mergeIntervals(in)).isDeepEqualTo(new int[][] {{-5, -1}, {0, 0}});
        }

        @Test
        void E07_extremeValuesWithoutOverflow() {
            int[][] in = {{0, Integer.MAX_VALUE}, {Integer.MIN_VALUE, 0}, {Integer.MAX_VALUE, Integer.MAX_VALUE}};
            assertThat(E07MergeIntervals.mergeIntervals(in))
                    .isDeepEqualTo(new int[][] {{Integer.MIN_VALUE, Integer.MAX_VALUE}});
        }

        @Test
        void E07_largeInputRunsInNLogN() {
            // [2i, 2i+1] não se tocam: saída = entrada ordenada
            int n = 500_000;
            List<int[]> list = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                list.add(new int[] {2 * i, 2 * i + 1});
            }
            Collections.shuffle(list, new Random(9));
            int[][] in = list.toArray(new int[0][]);

            int[][] result = assertTimeoutPreemptively(Duration.ofSeconds(2), () -> E07MergeIntervals.mergeIntervals(in));

            assertThat(result).hasNumberOfRows(n);
            for (int i = 0; i < n; i++) {
                if (result[i][0] != 2 * i || result[i][1] != 2 * i + 1) {
                    throw new AssertionError("posição " + i + " incorreta");
                }
            }
        }
    }
}
