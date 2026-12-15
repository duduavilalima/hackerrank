package com.example.hackerrank.practice.api.trades.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * S03 — Parâmetros de paginação inválidos ({@code page}, {@code size} ou {@code sort}).
 * Vira 400 em formato ProblemDetail, com a extensão {@code errors} ({@code { "parâmetro": "mensagem" }}).
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s03--paginação-e-ordenação--20-min">Enunciado S03</a>
 */
public class InvalidPageRequestException extends RuntimeException {

    private final Map<String, String> errors;

    public InvalidPageRequestException(Map<String, String> errors) {
        super("Invalid pagination parameters");
        this.errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
