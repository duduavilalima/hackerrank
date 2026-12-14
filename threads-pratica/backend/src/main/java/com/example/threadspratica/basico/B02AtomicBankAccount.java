package com.example.threadspratica.basico;

import java.util.concurrent.atomic.AtomicLong;

/**
 * B02 (variante) — Conta bancária thread-safe sem lock, usando {@link AtomicLong} e CAS.
 *
 * <p>Mesmo contrato de {@link B02SafeBankAccount}.
 */
public class B02AtomicBankAccount {

    private final AtomicLong balance;

    public B02AtomicBankAccount(long initialBalance) {
        if (initialBalance < 0) throw new IllegalArgumentException("Saldo inicial não pode ser negativo");
        this.balance = new AtomicLong(initialBalance);
    }

    public void deposit(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Valor do depósito deve ser positivo");
        balance.addAndGet(amount);
    }

    public boolean withdraw(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Valor do saque deve ser positivo");
        while (true) {
            long current = balance.get();
            if (current < amount) return false;
            if (balance.compareAndSet(current, current - amount)) return true;
            // outra thread alterou o saldo entre o get e o CAS: tenta de novo
        }
    }

    public long balance() {
        return balance.get();
    }
}
