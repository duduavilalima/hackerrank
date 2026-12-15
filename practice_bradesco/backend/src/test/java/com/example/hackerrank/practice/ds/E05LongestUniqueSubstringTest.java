package com.example.hackerrank.practice.ds;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** E05 — Maior substring sem caracteres repetidos (O(n)). */
class E05LongestUniqueSubstringTest {

    @Nested
    @Tag("visible")
    class Visible {

        @ParameterizedTest
        @CsvSource({"abcabcbb,3", "bbbbb,1", "pwwkew,3"})
        void E05_shouldFindLongestUniqueSubstring(String s, int expected) {
            assertThat(E05LongestUniqueSubstring.longestUniqueSubstring(s)).isEqualTo(expected);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void E05_emptyStringReturnsZero() {
            assertThat(E05LongestUniqueSubstring.longestUniqueSubstring("")).isZero();
        }

        @Test
        void E05_singleCharReturnsOne() {
            assertThat(E05LongestUniqueSubstring.longestUniqueSubstring("z")).isEqualTo(1);
            assertThat(E05LongestUniqueSubstring.longestUniqueSubstring(" ")).isEqualTo(1);
        }

        @ParameterizedTest
        @CsvSource({"abba,2", "dvdf,3", "tmmzuxt,5", "aab,2"})
        void E05_windowMustNotMoveBackwards(String s, int expected) {
            assertThat(E05LongestUniqueSubstring.longestUniqueSubstring(s)).isEqualTo(expected);
        }

        @Test
        void E05_nonAsciiCharacters() {
            assertThat(E05LongestUniqueSubstring.longestUniqueSubstring("áéíáé€")).isEqualTo(4);
        }

        @Test
        void E05_largeInputRunsInLinearTime() {
            // 50.000 chars distintos repetidos 20 vezes: resposta 50.000
            StringBuilder block = new StringBuilder();
            for (char c = 0; c < 50_000; c++) {
                block.append(c);
            }
            String s = block.toString().repeat(20);

            int result = assertTimeoutPreemptively(Duration.ofSeconds(1),
                    () -> E05LongestUniqueSubstring.longestUniqueSubstring(s));

            assertThat(result).isEqualTo(50_000);
        }
    }
}
