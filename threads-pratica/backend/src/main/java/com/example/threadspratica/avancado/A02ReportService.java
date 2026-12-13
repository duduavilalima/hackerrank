package com.example.threadspratica.avancado;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import com.example.threadspratica.avancado.A02Clients.OrderClient;
import com.example.threadspratica.avancado.A02Clients.Report;
import com.example.threadspratica.avancado.A02Clients.UserClient;

/**
 * A02 — Relatório assíncrono (CompletableFuture).
 *
 * <p>Monte o {@link Report} de um usuário combinando duas chamadas remotas bloqueantes.
 *
 * <ul>
 *   <li>Retorna imediatamente: as chamadas rodam no {@code executor} recebido, nunca na thread
 *       chamadora nem no {@code ForkJoinPool.commonPool}.</li>
 *   <li>{@code users} e {@code orders} são chamados <b>em paralelo</b>.</li>
 *   <li>Se {@code orders} falhar ou demorar mais que {@link #ORDERS_TIMEOUT_MS}, o relatório sai com
 *       0 pedidos e total zero.</li>
 *   <li>Se {@code users} falhar, o future completa com erro e a causa é a exceção original.</li>
 *   <li>{@code total} é a soma dos {@code total} dos pedidos.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../ENUNCIADO.md#a02--relatório-assíncrono-completablefuture">Enunciado A02</a>
 */
public final class A02ReportService {

    /** Tempo máximo de espera pelos pedidos. */
    public static final long ORDERS_TIMEOUT_MS = 500;

    private A02ReportService() {
    }

    public static CompletableFuture<Report> buildReport(long userId, UserClient users, OrderClient orders,
            Executor executor) {
        throw new UnsupportedOperationException("TODO: A02");
    }
}
