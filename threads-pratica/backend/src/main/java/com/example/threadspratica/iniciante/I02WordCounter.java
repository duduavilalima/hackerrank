package com.example.threadspratica.iniciante;

import java.util.List;
import java.util.Map;

/**
 * I02 — Produtor/consumidor (BlockingQueue).
 *
 * <p>Cada lista de {@code producers} é publicada por uma thread produtora numa
 * {@code BlockingQueue} limitada a {@link #QUEUE_CAPACITY} elementos. {@code consumers} threads
 * consumidoras retiram as palavras e contam as ocorrências. Quando todos os produtores terminam,
 * os consumidores são encerrados com uma <i>poison pill</i>.
 *
 * <ul>
 *   <li>Retorna palavra → quantidade de ocorrências.</li>
 *   <li>Qualquer string é uma palavra válida, inclusive {@code ""}, {@code "END"} ou
 *       {@code "POISON"}: a pill não pode ser confundida com dados.</li>
 *   <li>Nunca trava, mesmo com muitos produtores e a fila pequena.</li>
 *   <li>Nenhuma thread fica viva ao retornar.</li>
 *   <li>{@code consumers <= 0}: {@link IllegalArgumentException}.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../ENUNCIADO.md#i02--produtorconsumidor-blockingqueue">Enunciado I02</a>
 */
public final class I02WordCounter {

    /** Capacidade da fila compartilhada. Faz parte do enunciado: não aumente. */
    public static final int QUEUE_CAPACITY = 10;

    private I02WordCounter() {
    }

    public static Map<String, Integer> countWords(List<List<String>> producers, int consumers) {
        throw new UnsupportedOperationException("TODO: I02");
    }
}
