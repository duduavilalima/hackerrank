package com.example.hackerrank.practice.core;

import java.math.BigDecimal;

/**
 * J01 — Transação de uma conta. Faz parte do enunciado (não precisa alterar).
 *
 * @param account nome da conta
 * @param amount  valor movimentado; valores negativos representam estornos
 */
public record Transaction(String account, BigDecimal amount) {
}
