package com.example.threadspratica.iniciante;

/** Exceção de I01: embrulha a falha original de uma tarefa (que fica em {@link #getCause()}). */
public class TaskFailedException extends RuntimeException {

    public TaskFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
