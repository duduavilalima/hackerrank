package com.example.threadspratica.avancado;

/**
 * A01 — Transferências sem deadlock (ordem de locks).
 *
 * <p>Banco com contas indexadas de {@code 0} a {@code n-1}, usado por muitas threads.
 *
 * <ul>
 *   <li>{@code transfer} é atômica: debita e credita juntas, ou nada acontece.</li>
 *   <li>Sem saldo suficiente: retorna {@code false}.</li>
 *   <li>Conta inexistente, {@code from == to} ou {@code amount <= 0}: {@link IllegalArgumentException}.</li>
 *   <li>Nunca entra em deadlock, mesmo com transferências cruzadas (A→B e B→A ao mesmo tempo).</li>
 *   <li>O total do banco se conserva e nenhum saldo fica negativo.</li>
 *   <li>Use um lock por conta: transferências entre contas distintas não devem esperar umas pelas
 *       outras.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../ENUNCIADO.md#a01--transferências-sem-deadlock-ordem-de-locks">Enunciado A01</a>
 */
public class A01Bank {

    public A01Bank(long[] initialBalances) {
        throw new UnsupportedOperationException("TODO: A01");
    }

    public boolean transfer(int from, int to, long amount) {
        throw new UnsupportedOperationException("TODO: A01");
    }

    public long balance(int account) {
        throw new UnsupportedOperationException("TODO: A01");
    }

    /** Soma de todos os saldos (só precisa ser exata quando não há transferências em andamento). */
    public long totalBalance() {
        throw new UnsupportedOperationException("TODO: A01");
    }
}
