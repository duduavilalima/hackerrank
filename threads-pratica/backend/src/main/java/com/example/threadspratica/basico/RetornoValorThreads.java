package com.example.threadspratica.basico;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Três formas de uma thread devolver um valor:
 * cada uma calcula Math.ceil(dividendo / divisor) com números aleatórios.
 */
public class RetornoValorThreads {

    // Cálculo compartilhado pelos três exemplos
    static double dividirEArredondar() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int dividendo = random.nextInt(1, 101); // 1 a 100
        int divisor = random.nextInt(1, 11);    // 1 a 10 (nunca zero)
        double divisao = (double) dividendo / divisor;
        double resultado = Math.ceil(divisao);
        System.out.printf("  [%s] %d / %d = %.4f -> Math.ceil = %.1f%n",
                Thread.currentThread().getName(), dividendo, divisor, divisao, resultado);
        return resultado;
    }

    // ---------------------------------------------------------------
    // 1) Campo na própria thread + join()
    // ---------------------------------------------------------------
    static class CalculoThread extends Thread {
        private double resultado; // o "valor de retorno"

        @Override
        public void run() {
            resultado = dividirEArredondar();
        }

        public double getResultado() {
            return resultado;
        }
    }

    static void exemploCampoComJoin() throws InterruptedException {
        System.out.println("1) Campo + join()");
        CalculoThread thread = new CalculoThread();
        thread.start();
        thread.join(); // espera terminar E garante a visibilidade do campo
        System.out.println("  main recebeu: " + thread.getResultado());
    }

    // ---------------------------------------------------------------
    // 2) Callable + ExecutorService + Future
    // ---------------------------------------------------------------
    static void exemploCallableFuture() throws InterruptedException, ExecutionException {
        System.out.println("2) Callable + Future");
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Callable<Double> tarefa = () -> dividirEArredondar();
            Future<Double> future = executor.submit(tarefa);
            Double resultado = future.get(); // bloqueia até o valor ficar pronto
            System.out.println("  main recebeu: " + resultado);
        } finally {
            executor.shutdown(); // sempre encerrar o executor, senão a JVM não termina
        }
    }

    // ---------------------------------------------------------------
    // 3) CompletableFuture
    // ---------------------------------------------------------------
    static void exemploCompletableFuture() {
        System.out.println("3) CompletableFuture");
        CompletableFuture<Double> cf = CompletableFuture.supplyAsync(() -> dividirEArredondar());
        Double resultado = cf.join(); // espera e devolve o valor
        System.out.println("  main recebeu: " + resultado);
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println("main roda em: " + Thread.currentThread().getName());
        exemploCampoComJoin();
        exemploCallableFuture();
        exemploCompletableFuture();
    }
}
