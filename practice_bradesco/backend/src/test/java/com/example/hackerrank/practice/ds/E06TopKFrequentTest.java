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

/** E06 — K mais frequentes, por frequência desc e valor asc em empate (O(n log k)). */
class E06TopKFrequentTest {

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void E06_shouldReturnKMostFrequent() {
            assertThat(E06TopKFrequent.topKFrequent(new int[] {1, 1, 1, 2, 2, 3}, 2)).containsExactly(1, 2);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void E06_emptyInputReturnsEmpty() {
            assertThat(E06TopKFrequent.topKFrequent(new int[0], 3)).isEmpty();
        }

        @Test
        void E06_singleElement() {
            assertThat(E06TopKFrequent.topKFrequent(new int[] {9}, 1)).containsExactly(9);
        }

        @Test
        void E06_kLargerThanDistinctReturnsAll() {
            assertThat(E06TopKFrequent.topKFrequent(new int[] {4, 4, 5}, 10)).containsExactly(4, 5);
        }

        @Test
        void E06_tiesBrokenBySmallerValue() {
            assertThat(E06TopKFrequent.topKFrequent(new int[] {3, 1, 2, 3, 1, 2, 7}, 2)).containsExactly(1, 2);
        }

        @Test
        void E06_negativeAndExtremeValues() {
            int[] a = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, -1, -1, -1, 0};
            assertThat(E06TopKFrequent.topKFrequent(a, 3)).containsExactly(-1, Integer.MIN_VALUE, 0);
        }

        @Test
        void E06_largeInputRunsInNLogK() {
            // valor v aparece v vezes (v = 1..1400) → os 10 mais frequentes são 1400..1391
            List<Integer> values = new ArrayList<>();
            for (int v = 1; v <= 1_400; v++) {
                for (int c = 0; c < v; c++) {
                    values.add(v);
                }
            }
            Collections.shuffle(values, new Random(5));
            int[] a = values.stream().mapToInt(Integer::intValue).toArray();

            List<Integer> result = assertTimeoutPreemptively(Duration.ofSeconds(1),
                    () -> E06TopKFrequent.topKFrequent(a, 10));

            assertThat(result).containsExactly(1400, 1399, 1398, 1397, 1396, 1395, 1394, 1393, 1392, 1391);
        }
    }
}
