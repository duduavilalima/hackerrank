package com.example.hackerrank.practice.core;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * J01 — Top N contas por valor movimentado (Coleções/Streams) · 15 min.
 *
 * <p>Dada uma lista de {@link Transaction}, retorne as {@code n} contas com maior total
 * movimentado, em ordem decrescente de total.
 *
 * <ul>
 *   <li>Empate de total: ordenar pelo nome da conta, em ordem crescente.</li>
 *   <li>Lista vazia retorna lista vazia.</li>
 *   <li>{@code n} maior que o número de contas retorna todas.</li>
 *   <li>Valores negativos (estornos) entram na soma.</li>
 *   <li>10⁵ transações em menos de 1 s.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j01--top-n-contas-por-valor-movimentado-coleçõesstreams--15-min">Enunciado J01</a>
 */
public final class J01TopAccounts {

    private J01TopAccounts() {
    }

    public static List<String> topAccounts(List<Transaction> txs, int n) {

        return txs.stream()
                .collect(Collectors.groupingBy(
                        Transaction::account,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::amount, BigDecimal::add)
                    )
                )
                .entrySet().stream()
                .sorted(
                    Map.Entry.<String, BigDecimal>comparingByValue()
                        .reversed()
                        .thenComparing(Map.Entry.comparingByKey())
                )
                .limit(n)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

    }
}
