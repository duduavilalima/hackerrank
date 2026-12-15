package com.example.hackerrank.practice.core;

/**
 * J05 — Lançada por {@link J05ParallelProcessor#processAll} quando algum worker falha.
 * {@link #getCause()} deve ser a exceção original lançada pelo worker.
 *
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j05--processamento-paralelo-com-limite-de-threads-concorrência--20-min">Enunciado J05</a>
 */
public class TaskProcessingException extends RuntimeException {

    public TaskProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
