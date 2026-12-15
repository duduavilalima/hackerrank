package com.example.hackerrank.practice.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** J03 — Calculadora com exceções. */
class J03CalculatorTest {

    private final J03Calculator calc = new J03Calculator();

    @Nested
    @Tag("visible")
    class Visible {

        @ParameterizedTest
        @CsvSource({"3,5,243", "2,4,16", "2,10,1024"})
        void J03_shouldComputePower(int n, int p, long expected) throws Exception {
            assertThat(calc.power(n, p)).isEqualTo(expected);
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @ParameterizedTest
        @CsvSource({"-1,2", "2,-1", "-3,-3"})
        void J03_negativeArgumentsThrowExactMessage(int n, int p) {
            assertThatThrownBy(() -> calc.power(n, p))
                    .isExactlyInstanceOf(Exception.class)
                    .hasMessage("n or p should not be negative.");
        }

        @Test
        void J03_bothZeroThrowsExactMessage() {
            assertThatThrownBy(() -> calc.power(0, 0))
                    .isExactlyInstanceOf(Exception.class)
                    .hasMessage("n and p should not be zero.");
        }

        @Test
        void J03_zeroBaseReturnsZero() throws Exception {
            assertThat(calc.power(0, 5)).isZero();
        }

        @Test
        void J03_zeroExponentReturnsOne() throws Exception {
            assertThat(calc.power(5, 0)).isEqualTo(1L);
        }

        @Test
        void J03_resultUsesLongRange() throws Exception {
            assertThat(calc.power(2, 40)).isEqualTo(1L << 40);
        }

        @Test
        void J03_powerStrictComputesPower() {
            assertThat(calc.powerStrict(3, 3)).isEqualTo(27L);
        }

        @Test
        void J03_powerStrictThrowsCustomExceptionForNegative() {
            assertThatThrownBy(() -> calc.powerStrict(-1, 2))
                    .isInstanceOf(InvalidPowerArgumentException.class)
                    .hasMessage("n or p should not be negative.");
        }

        @Test
        void J03_powerStrictThrowsCustomExceptionForBothZero() {
            assertThatThrownBy(() -> calc.powerStrict(0, 0))
                    .isInstanceOf(InvalidPowerArgumentException.class)
                    .hasMessage("n and p should not be zero.");
        }
    }
}
