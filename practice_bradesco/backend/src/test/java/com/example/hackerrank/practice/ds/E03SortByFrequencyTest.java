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

/** E03 — Palavras distintas por frequência desc e depois alfabética (O(n log n)). */
class E03SortByFrequencyTest {

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void E03_shouldSortByFrequencyDesc() {
            List<String> words = List.of("b", "a", "b", "c", "a", "b");
            assertThat(E03SortByFrequency.sortByFrequency(words)).containsExactly("b", "a", "c");
        }

        @Test
        void E03_shouldBreakTiesAlphabetically() {
            List<String> words = List.of("pear", "apple", "fig", "apple", "pear", "fig");
            assertThat(E03SortByFrequency.sortByFrequency(words)).containsExactly("apple", "fig", "pear");
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void E03_emptyInputReturnsEmpty() {
            assertThat(E03SortByFrequency.sortByFrequency(List.of())).isEmpty();
        }

        @Test
        void E03_singleWord() {
            assertThat(E03SortByFrequency.sortByFrequency(List.of("solo"))).containsExactly("solo");
        }

        @Test
        void E03_allDuplicatesCollapseToOne() {
            assertThat(E03SortByFrequency.sortByFrequency(List.of("x", "x", "x", "x"))).containsExactly("x");
        }

        @Test
        void E03_alphabeticalTieUsesNaturalStringOrder() {
            // ordem natural de String: maiúsculas antes de minúsculas
            assertThat(E03SortByFrequency.sortByFrequency(List.of("b", "B", "a", "A")))
                    .containsExactly("A", "B", "a", "b");
        }

        @Test
        void E03_largeInputRunsInNLogN() {
            // w{i} aparece i+1 vezes → resultado esperado conhecido por construção
            int distinct = 1_400; // ~980k palavras no total
            List<String> words = new ArrayList<>();
            List<String> expected = new ArrayList<>();
            for (int i = 0; i < distinct; i++) {
                String w = String.format("w%05d", i);
                for (int k = 0; k <= i; k++) {
                    words.add(w);
                }
            }
            for (int i = distinct - 1; i >= 0; i--) {
                expected.add(String.format("w%05d", i));
            }
            Collections.shuffle(words, new Random(3));

            List<String> result = assertTimeoutPreemptively(Duration.ofSeconds(2),
                    () -> E03SortByFrequency.sortByFrequency(words));

            assertThat(result).containsExactlyElementsOf(expected);
        }
    }
}
