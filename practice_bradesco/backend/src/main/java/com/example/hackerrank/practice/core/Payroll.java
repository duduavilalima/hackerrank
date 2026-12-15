package com.example.hackerrank.practice.core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * J02 — Operações sobre a folha de pagamento.
 *
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j02--folha-de-pagamento-polimórfica-orientação-a-objetos--20-min">Enunciado J02</a>
 */
public final class Payroll {

    private Payroll() {
    }

    public static BigDecimal total(List<Employee> employeeList) {
        return employeeList.stream().map(Employee::calculateSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_EVEN);
    }

    public static Map<String, BigDecimal> byType(List<Employee> employeeList) {
        return employeeList.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getClass().getSimpleName(),
                        Collectors.mapping(Employee::calculateSalary,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().setScale(2, RoundingMode.HALF_EVEN)));
    }
}
