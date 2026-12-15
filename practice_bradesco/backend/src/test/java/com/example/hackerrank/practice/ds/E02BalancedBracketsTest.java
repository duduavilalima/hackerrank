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

/** E02 — Balanced Brackets (O(n)). */
class E02BalancedBracketsTest {

    @Nested
    @Tag("visible")
    class Visible {

        @ParameterizedTest
        @CsvSource({"'{[()]}',YES", "'{[(])}',NO", "'{{[[(())]]}}',YES"})
        void E02_shouldClassifyClassicCases(String s, String expected) {
            assertThat(E02BalancedBrackets.isBalanced(s)).isEqualTo(expected);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void E02_emptyStringIsBalanced() {
            assertThat(E02BalancedBrackets.isBalanced("")).isEqualTo("YES");
        }

        @ParameterizedTest
        @CsvSource({"'(',NO", "')',NO", "'[',NO", "'}',NO"})
        void E02_singleBracketIsNotBalanced(String s, String expected) {
            assertThat(E02BalancedBrackets.isBalanced(s)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({"'(((',NO", "')))',NO", "'())(',NO", "'([)]',NO", "'(]',NO", "'()[]{}',YES", "'(())',YES"})
        void E02_repeatedAndMismatchedBrackets(String s, String expected) {
            assertThat(E02BalancedBrackets.isBalanced(s)).isEqualTo(expected);
        }

        @Test
        void E02_deepNestingRunsInLinearTime() {
            int depth = 500_000;
            String open = "([{".repeat(depth / 3);
            String close = new StringBuilder("}])".repeat(depth / 3)).toString();
            String s = open + close;

            assertThat(assertTimeoutPreemptively(Duration.ofSeconds(1), () -> E02BalancedBrackets.isBalanced(s)))
                    .isEqualTo("YES");
        }

        @Test
        void E02_largeRandomUnbalancedInput() {
            Random random = new Random(7);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 300_000; i++) {
                sb.append("()");
                if (random.nextInt(1000) == 0) {
                    sb.append("[]");
                }
            }
            sb.append('{'); // sobra um aberto no fim
            String s = sb.toString();

            assertThat(assertTimeoutPreemptively(Duration.ofSeconds(1), () -> E02BalancedBrackets.isBalanced(s)))
                    .isEqualTo("NO");
        }
    }
}
