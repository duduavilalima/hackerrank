package com.example.threadspratica.intermediario;

import java.util.concurrent.Callable;

/**
 * M01 — Limitador de concorrência (Semaphore).
 *
 * <p>Garante que no máximo {@code maxConcurrent} tarefas executem ao mesmo tempo através de
 * {@link #execute(Callable)}; as demais chamadas bloqueiam até haver vaga.
 *
 * <ul>
 *   <li>{@code maxConcurrent <= 0}: {@link IllegalArgumentException}.</li>
 *   <li>{@code execute} devolve o resultado da tarefa ou relança a <b>mesma</b> exceção que ela lançou.</li>
 *   <li>A vaga é sempre devolvida, inclusive quando a tarefa falha: {@link #available()} volta a
 *       {@code maxConcurrent} quando nada está executando.</li>
 *   <li>Thread interrompida enquanto espera vaga: lança {@link InterruptedException} sem consumir
 *       nem devolver vaga a mais.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../ENUNCIADO.md#m01--limitador-de-concorrência-semaphore">Enunciado M01</a>
 */
public class M01ConcurrencyLimiter {

    public M01ConcurrencyLimiter(int maxConcurrent) {
        throw new UnsupportedOperationException("TODO: M01");
    }

    public <T> T execute(Callable<T> task) throws Exception {
        throw new UnsupportedOperationException("TODO: M01");
    }

    /** Vagas livres neste momento. */
    public int available() {
        throw new UnsupportedOperationException("TODO: M01");
    }
}
