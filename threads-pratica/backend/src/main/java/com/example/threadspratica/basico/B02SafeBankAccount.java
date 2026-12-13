package com.example.threadspratica.basico;

/**
 * B02 — Conta bancária thread-safe (synchronized).
 *
 * <p>Conta com saldo em centavos ({@code long}) usada por várias threads ao mesmo tempo.
 *
 * <ul>
 *   <li>Saldo inicial negativo: {@link IllegalArgumentException}.</li>
 *   <li>{@code deposit}/{@code withdraw} com valor {@code <= 0}: {@link IllegalArgumentException}.</li>
 *   <li>{@code withdraw} sem saldo suficiente retorna {@code false} e não altera o saldo.</li>
 *   <li>Sob concorrência, nenhum depósito se perde e o saldo nunca fica negativo.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../ENUNCIADO.md#b02--conta-bancária-thread-safe-synchronized">Enunciado B02</a>
 */
public class B02SafeBankAccount {

    public B02SafeBankAccount(long initialBalance) {
        throw new UnsupportedOperationException("TODO: B02");
    }

    public void deposit(long amount) {
        throw new UnsupportedOperationException("TODO: B02");
    }

    public boolean withdraw(long amount) {
        throw new UnsupportedOperationException("TODO: B02");
    }

    public long balance() {
        throw new UnsupportedOperationException("TODO: B02");
    }
}
