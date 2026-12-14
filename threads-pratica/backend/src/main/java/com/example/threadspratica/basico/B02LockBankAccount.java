package com.example.threadspratica.basico;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * B02 (variante) — Conta bancária thread-safe usando {@link ReentrantLock} explícito.
 *
 * <p>Mesmo contrato de {@link B02SafeBankAccount}.
 */
public class B02LockBankAccount {

    private final Lock lock = new ReentrantLock();
    private long balance;

    public B02LockBankAccount(long initialBalance) {
        if (initialBalance < 0) throw new IllegalArgumentException("Saldo inicial não pode ser negativo");
        this.balance = initialBalance;
    }

    public void deposit(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Valor do depósito deve ser positivo");
        lock.lock();
        try {
            balance += amount;
        } finally {
            lock.unlock();
        }
    }

    public boolean withdraw(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Valor do saque deve ser positivo");
        lock.lock();
        try {
            if (balance < amount) return false;
            balance -= amount;
            return true;
        } finally {
            lock.unlock();
        }
    }

    public long balance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }
}
