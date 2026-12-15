package com.example.hackerrank.practice.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * J02 — Estagiário: salário fixo com teto de 2000.00 (se informado acima disso, usar 2000.00).
 *
 * @see Employee
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j02--folha-de-pagamento-polimórfica-orientação-a-objetos--20-min">Enunciado J02</a>
 */
public class Intern extends Employee {

    private final BigDecimal fixedSalary;

    public Intern(String name, BigDecimal fixedSalary) {
        super(name);
        if (fixedSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valores negativos não são permitidos.");
        }
        this.fixedSalary = (fixedSalary.compareTo(new BigDecimal("2000.00")) > 0 ? new BigDecimal("2000.00") : fixedSalary)
                .setScale(2, RoundingMode.HALF_EVEN);
    }

    @Override
    public BigDecimal calculateSalary() {
        return this.fixedSalary;
    }
}
