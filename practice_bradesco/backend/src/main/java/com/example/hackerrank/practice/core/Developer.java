package com.example.hackerrank.practice.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * J02 — Desenvolvedor: salário = {@code hoursWorked × hourlyRate}.
 *
 * @see Employee
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j02--folha-de-pagamento-polimórfica-orientação-a-objetos--20-min">Enunciado J02</a>
 */
public class Developer extends Employee {

    private final BigDecimal hoursWorked;
    private final BigDecimal hourlyRate;

    public Developer(String name, BigDecimal hoursWorked, BigDecimal hourlyRate) {
        super(name);
        if (hoursWorked.compareTo(BigDecimal.ZERO) < 0 || hourlyRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valores negativos não são permitidos.");
        }
        this.hoursWorked = hoursWorked;
        this.hourlyRate = hourlyRate;
    }

    @Override
    public BigDecimal calculateSalary() {
        return hoursWorked.multiply(hourlyRate).setScale(2, RoundingMode.HALF_EVEN);
    }
}
