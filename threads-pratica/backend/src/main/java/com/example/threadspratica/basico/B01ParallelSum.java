package com.example.threadspratica.basico;

/**
 * B01 — Soma paralela (Thread e join).
 *
 * <p>Some os elementos de {@code values} dividindo o array em {@code threads} fatias. Cada fatia
 * é somada por uma {@link Thread} criada por você; a thread chamadora espera todas com
 * {@link Thread#join()} e combina os resultados parciais.
 *
 * <ul>
 *   <li>Array vazio retorna 0.</li>
 *   <li>{@code threads} maior que o tamanho do array é permitido.</li>
 *   <li>{@code threads <= 0} ou {@code values == null}: {@link IllegalArgumentException}.</li>
 *   <li>O resultado é {@code long}: a soma não pode estourar {@code int}.</li>
 *   <li>10⁷ elementos em menos de 2 s.</li>
 * </ul>
 *
 * @see <a href="../../../../../../../../ENUNCIADO.md#b01--soma-paralela-thread-e-join">Enunciado B01</a>
 */
public final class B01ParallelSum {

    public static void main(String arqs[]) {
        int[] ar = {1,2,3,4,5,6,7,8,9,10,11,12};

        System.out.println(parallelSum(ar, 11));

    }

    private B01ParallelSum() {
    }

    static final long somar(int[] values, int ini, int fim) {
        long soma = 0;
        for(int i = ini; i < fim; i++) {
            soma += values[i];
        }

        return soma;
    }

    public static long parallelSum(int[] values, int threads) {
        if (values == null) throw new IllegalArgumentException("Values não pode ser nulo");
        if (threads < 1) throw new IllegalArgumentException("threads tem que ser mais que zero");
        if (values.length == 0) return 0L;

        long total = 0;        
        int tam = values.length;
        int numThreads = Math.min(values.length, threads);
        Thread[] workers = new Thread[numThreads];
        long[] parciais = new long[numThreads];

        for (int indice = 0; indice < numThreads; indice++) {
            int ini = (int)((long) indice * tam / numThreads);
            int fim = (int)((long) (indice+1) * tam / numThreads);
            int index = indice;
            Thread worker = new Thread(() -> {
                parciais[index] = somar(values, ini, fim);
            });
            workers[indice] = worker;
            worker.start();            
        }

        for (Thread t : workers) {
            try {
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        for (long parcial : parciais)
            total += parcial;
        
        return total;
    }
}
