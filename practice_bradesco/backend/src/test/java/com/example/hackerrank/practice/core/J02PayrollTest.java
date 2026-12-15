package com.example.hackerrank.practice.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** J02 — Folha de pagamento polimórfica. */
class J02PayrollTest {

    private static BigDecimal bd(String v) {
        return new BigDecimal(v);
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void J02_managerSalaryIsBasePlusBonus() {
            assertThat(new Manager("Ana", bd("5000"), bd("1500.50")).calculateSalary()).isEqualTo(bd("6500.50"));
        }

        @Test
        void J02_developerSalaryIsHoursTimesRate() {
            assertThat(new Developer("Bia", bd("160"), bd("50.25")).calculateSalary()).isEqualTo(bd("8040.00"));
        }

        @Test
        void J02_internSalaryIsFixed() {
            assertThat(new Intern("Caio", bd("1500")).calculateSalary()).isEqualTo(bd("1500.00"));
        }

        @Test
        void J02_shouldKeepEmployeeName() {
            assertThat(new Intern("Caio", bd("1500")).getName()).isEqualTo("Caio");
        }

        @Test
        void J02_totalSumsAllSalaries() {
            List<Employee> staff = List.of(
                    new Manager("Ana", bd("5000"), bd("1000")),
                    new Developer("Bia", bd("10"), bd("100")),
                    new Intern("Caio", bd("1500")));

            assertThat(Payroll.total(staff)).isEqualTo(bd("8500.00"));
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void J02_internSalaryIsCappedAt2000() {
            assertThat(new Intern("Caio", bd("3500")).calculateSalary()).isEqualTo(bd("2000.00"));
            assertThat(new Intern("Dani", bd("2000")).calculateSalary()).isEqualTo(bd("2000.00"));
        }

        @Test
        void J02_shouldRoundHalfEvenWithTwoDecimals() {
            // 1 × 10.125 = 10.125 → 10.12 (HALF_EVEN); 1 × 10.135 → 10.14
            assertThat(new Developer("x", bd("1"), bd("10.125")).calculateSalary()).isEqualTo(bd("10.12"));
            assertThat(new Developer("y", bd("1"), bd("10.135")).calculateSalary()).isEqualTo(bd("10.14"));
            assertThat(new Manager("z", bd("0.005"), bd("0")).calculateSalary()).isEqualTo(bd("0.00"));
        }

        @Test
        void J02_totalOfEmptyListIsZeroWithTwoDecimals() {
            assertThat(Payroll.total(List.of())).isEqualTo(bd("0.00"));
        }

        @Test
        void J02_byTypeGroupsBySimpleClassName() {
            List<Employee> staff = List.of(
                    new Manager("Ana", bd("5000"), bd("1000")),
                    new Manager("Edu", bd("4000"), bd("0")),
                    new Developer("Bia", bd("10"), bd("100")),
                    new Intern("Caio", bd("2500")));

            assertThat(Payroll.byType(staff))
                    .hasSize(3)
                    .containsEntry("Manager", bd("10000.00"))
                    .containsEntry("Developer", bd("1000.00"))
                    .containsEntry("Intern", bd("2000.00"));
        }

        @Test
        void J02_byTypeOfEmptyListIsEmpty() {
            assertThat(Payroll.byType(List.of())).isEmpty();
        }

        @ParameterizedTest
        @ValueSource(strings = {"manager-base", "manager-bonus", "developer-hours", "developer-rate", "intern"})
        void J02_negativeValuesInConstructorThrowIllegalArgument(String which) {
            BigDecimal neg = bd("-0.01");
            BigDecimal ok = bd("10");
            assertThatThrownBy(() -> {
                switch (which) {
                    case "manager-base" -> new Manager("a", neg, ok);
                    case "manager-bonus" -> new Manager("a", ok, neg);
                    case "developer-hours" -> new Developer("a", neg, ok);
                    case "developer-rate" -> new Developer("a", ok, neg);
                    default -> new Intern("a", neg);
                }
            }).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void J02_fieldsArePrivateAndFinal() {
            assertPrivateFinalFields(Employee.class, 1);
            assertPrivateFinalFields(Manager.class, 2);
            assertPrivateFinalFields(Developer.class, 2);
            assertPrivateFinalFields(Intern.class, 1);
        }

        private void assertPrivateFinalFields(Class<?> type, int minFields) {
            Field[] fields = Arrays.stream(type.getDeclaredFields()).filter(f -> !f.isSynthetic()).toArray(Field[]::new);
            assertThat(fields).as("campos declarados em %s", type.getSimpleName()).hasSizeGreaterThanOrEqualTo(minFields);
            for (Field f : fields) {
                assertThat(Modifier.isPrivate(f.getModifiers())).as("%s.%s é private", type.getSimpleName(), f.getName()).isTrue();
                assertThat(Modifier.isFinal(f.getModifiers())).as("%s.%s é final", type.getSimpleName(), f.getName()).isTrue();
            }
        }
    }
}
