package com.example.threadspratica.iniciante;

import java.util.List;
import java.util.concurrent.Callable;

/**
 * I01 — Tarefas em pool com resultados em ordem (ExecutorService e Future).
 *
 * <p>Execute todas as {@code tasks} num pool de {@code poolSize} threads e devolva os resultados
 * <b>na mesma ordem da lista de entrada</b>, independentemente da ordem em que terminarem.
 *
 * <ul>
 *   <li>No máximo {@code poolSize} tarefas rodando ao mesmo tempo.</li>
 *   <li>Se uma tarefa falhar, lance {@link TaskFailedException} com a exceção original como causa
 *       (não a {@code ExecutionException}).</li>
 *   <li>O executor é encerrado ao final, com sucesso ou falha: nenhuma thread fica viva.</li>
 *   <li>Lista vazia retorna lista vazia; {@code poolSize <= 0}: {@link IllegalArgumentException}.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../ENUNCIADO.md#i01--tarefas-em-pool-com-resultados-em-ordem-executorservice-e-future">Enunciado I01</a>
 */
public final class I01TaskRunner {

    private I01TaskRunner() {
    }

    public static <T> List<T> runAll(List<Callable<T>> tasks, int poolSize) {
        throw new UnsupportedOperationException("TODO: I01");
    }
}
