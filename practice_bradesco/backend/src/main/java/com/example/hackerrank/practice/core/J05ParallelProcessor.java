package com.example.hackerrank.practice.core;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

/**
 * J05 — Processamento paralelo com limite de threads (Concorrência) · 20 min.
 *
 * <p>Some os resultados de {@code worker} aplicado a cada tarefa usando <strong>no máximo 4
 * threads</strong>.
 *
 * <ul>
 *   <li>Nunca mais que 4 execuções simultâneas.</li>
 *   <li>Se algum worker lançar exceção, lance {@link TaskProcessingException} com a causa original.</li>
 *   <li>O executor é sempre encerrado ({@code shutdown}) no {@code finally}.</li>
 *   <li>20 tarefas de 100 ms cada terminam em menos de 1 s.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../../docs/hackerrank-pratica.md#j05--processamento-paralelo-com-limite-de-threads-concorrência--20-min">Enunciado J05</a>
 */
public final class J05ParallelProcessor {

    /** Limite de execuções simultâneas: o pool nunca cria mais threads que isso. */
    static final int MAX_THREADS = 4;

    private J05ParallelProcessor() {
    }

    public static int processAll(List<String> tasks, Function<String, Integer> worker) {
        if (tasks.isEmpty()) {
            return 0;
        }

        // Pool fixo: no máximo MAX_THREADS tarefas rodam ao mesmo tempo; as demais esperam na fila.
        ExecutorService executor = Executors.newFixedThreadPool(Math.min(MAX_THREADS, tasks.size()));
        List<Future<Integer>> futures = new ArrayList<>(tasks.size());
        try {
            for (String task : tasks) {
                futures.add(executor.submit(() -> worker.apply(task)));
            }

            int sum = 0;
            for (Future<Integer> future : futures) {
                sum += future.get(); // bloqueia até a tarefa terminar
            }
            return sum;
        } catch (ExecutionException e) {
            // O Future embrulha a exceção do worker: getCause() é a original.
            cancelAll(futures);
            throw new TaskProcessingException("Falha ao processar tarefa", e.getCause());
        } catch (InterruptedException e) {
            // Quem chamou foi interrompido: restaura a flag e para o trabalho pendente.
            Thread.currentThread().interrupt();
            cancelAll(futures);
            throw new TaskProcessingException("Processamento interrompido", e);
        } finally {
            // Sempre encerra o pool, com sucesso ou falha; senão as threads ficam vivas.
            executor.shutdown();
        }
    }

    /** Cancela as tarefas que ainda não terminaram (interrompe as que estão rodando). */
    private static void cancelAll(List<Future<Integer>> futures) {
        for (Future<Integer> future : futures) {
            future.cancel(true);
        }
    }
}
