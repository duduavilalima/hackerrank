package com.example.hackerrank.practice.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * J02 — Gerente: salário = {@code baseSalary + bonus}.
 *
 * @see Employee
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j02--folha-de-pagamento-polimórfica-orientação-a-objetos--20-min">Enunciado J02</a>
 */
public class Manager extends Employee {

    // TODO J02: campos baseSalary e bonus (privados e imutáveis) e validação de negativos
    private final BigDecimal baseSalary;
    private final BigDecimal bonus;

    public Manager(String name, BigDecimal baseSalary, BigDecimal bonus) {
        super(name);
        if (baseSalary.compareTo(BigDecimal.ZERO) < 0 || bonus.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valores negativos não são permitidos.");
        }
        this.baseSalary = baseSalary;
        this.bonus = bonus;
    }

    @Override
    public BigDecimal calculateSalary() {
        return baseSalary.add(bonus).setScale(2, RoundingMode.HALF_EVEN);
    }
}
