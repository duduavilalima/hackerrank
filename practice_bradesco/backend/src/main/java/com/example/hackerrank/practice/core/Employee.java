package com.example.hackerrank.practice.core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * J02 — Folha de pagamento polimórfica (Orientação a objetos) · 20 min.
 *
 * <p>Classe abstrata com {@code name} e o método abstrato {@link #calculateSalary()}.
 *
 * <ul>
 *   <li>Campos privados e imutáveis (declare-os você: o teste verifica por reflexão).</li>
 *   <li>Valores negativos no construtor lançam {@link IllegalArgumentException}.</li>
 *   <li>Arredondamento {@code HALF_EVEN} com 2 casas.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j02--folha-de-pagamento-polimórfica-orientação-a-objetos--20-min">Enunciado J02</a>
 */
public abstract class Employee {

    private final String name;

    protected Employee(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /** Salário com 2 casas decimais, arredondado com {@code HALF_EVEN}. */
    public abstract BigDecimal calculateSalary();

}
