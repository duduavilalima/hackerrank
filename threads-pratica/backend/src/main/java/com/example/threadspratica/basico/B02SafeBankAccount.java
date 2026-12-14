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

    private long balance;

    public B02SafeBankAccount(long initialBalance) {
        if (initialBalance < 0) throw new IllegalArgumentException("Initial Balance must be positive");
        
        this.balance = initialBalance;
    }

    public synchronized  void deposit(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount greater than zero");
        
        this.balance += amount;
    }

    public synchronized  boolean withdraw(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount greater than zero");
        if (amount > balance)
            return false;

        this.balance -= amount;
        return true;
    }

    public synchronized  long balance() {
        return this.balance;
    }
}
