# J05: processamento paralelo com limite de threads

Classes desta pasta: `J05ParallelProcessor`, `TaskProcessingException`.
Teste: `backend/src/test/java/com/example/hackerrank/practice/core/J05ParallelProcessorTest.java`.
Enunciado: [`docs/hackerrank-pratica.md`](../../../../../../../../../docs/hackerrank-pratica.md#j05--processamento-paralelo-com-limite-de-threads-concorrência--20-min).

## 1. O problema

```java
public static int processAll(List<String> tasks, Function<String, Integer> worker)
```

Cada tarefa passa por um `worker` lento, que simula, por exemplo, uma chamada HTTP de 100 ms. O método precisa somar os resultados.

- **Em sequência**, 20 tarefas × 100 ms = **2 s**.
- **Em paralelo sem limite**, seriam 20 threads ao mesmo tempo. Num sistema real isso pode derrubar o serviço chamado ou esgotar conexões e memória.
- **O enunciado pede o meio-termo**: paralelo, mas com **no máximo 4 execuções ao mesmo tempo**. O nome desse padrão é *bounded concurrency* (concorrência limitada).

Os critérios cobrem quatro preocupações diferentes:
1. **Limite**: nunca mais que 4 execuções simultâneas.
2. **Desempenho**: 20 tarefas de 100 ms terminam em menos de 1 s.
3. **Erros**: falha no worker vira `TaskProcessingException`, com a causa original.
4. **Recursos**: o executor é sempre encerrado.

## 2. Visão geral do código

```java
public static int processAll(List<String> tasks, Function<String, Integer> worker) {
    if (tasks.isEmpty()) {
        return 0;
    }

    ExecutorService executor = Executors.newFixedThreadPool(Math.min(MAX_THREADS, tasks.size()));
    List<Future<Integer>> futures = new ArrayList<>(tasks.size());
    try {
        for (String task : tasks) {
            futures.add(executor.submit(() -> worker.apply(task)));
        }

        int sum = 0;
        for (Future<Integer> future : futures) {
            sum += future.get();
        }
        return sum;
    } catch (ExecutionException e) {
        cancelAll(futures);
        throw new TaskProcessingException("Falha ao processar tarefa", e.getCause());
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        cancelAll(futures);
        throw new TaskProcessingException("Processamento interrompido", e);
    } finally {
        executor.shutdown();
    }
}
```

O fluxo tem três fases: **enviar** todas as tarefas, **coletar** os resultados e **encerrar** o pool.

## 3. Passo a passo

### 3.1 Lista vazia

```java
if (tasks.isEmpty()) {
    return 0;
}
```

A soma de nada é 0. Esse retorno antecipado também evita um erro: `newFixedThreadPool(0)` lança `IllegalArgumentException`, e é isso que `Math.min(4, 0)` daria. Além disso, não faz sentido criar threads para não fazer nada.

### 3.2 O pool fixo: de onde vem o limite de 4

```java
ExecutorService executor = Executors.newFixedThreadPool(Math.min(MAX_THREADS, tasks.size()));
```

Um `ExecutorService` separa **o que fazer** (as tarefas) de **quem faz** (as threads). Por dentro, o `newFixedThreadPool(n)` é:

```java
new ThreadPoolExecutor(n, n, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>());
```

- **Exatamente `n` threads**: o mínimo e o máximo são iguais, então o pool nunca cresce além de `n`.
- **Fila sem limite** (`LinkedBlockingQueue`): as tarefas que chegam enquanto as `n` threads estão ocupadas esperam na fila.
- Quando uma thread termina uma tarefa, ela pega a próxima da fila.

Por isso o limite de 4 é garantido **pela estrutura**, não por contagem manual: com 4 threads, não há como rodar 5 tarefas ao mesmo tempo.

O `Math.min(MAX_THREADS, tasks.size())` evita criar threads ociosas. Com 2 tarefas, bastam 2 threads.

### 3.3 Enviando as tarefas: `submit` e `Future`

```java
for (String task : tasks) {
    futures.add(executor.submit(() -> worker.apply(task)));
}
```

- `() -> worker.apply(task)` é um `Callable<Integer>`: uma tarefa que **devolve um valor** e pode lançar exceção. (`Runnable` não devolve nada.)
- O `submit` **não espera** a tarefa rodar. Ele coloca a tarefa na fila e devolve um `Future<Integer>` na hora.
- Um `Future` é um recibo: "o resultado vai estar aqui quando ficar pronto".

Esse laço termina quase instantaneamente. As 4 threads já começam a trabalhar enquanto ele ainda está enviando.

**Detalhe da lambda:** ela usa `task` e `worker`, variáveis de fora dela. O Java só permite isso se elas forem *effectively final*, ou seja, nunca reatribuídas. No for-each, cada volta do laço cria um `task` novo, então cada lambda guarda o seu próprio valor.

### 3.4 Coletando os resultados: `future.get()`

```java
int sum = 0;
for (Future<Integer> future : futures) {
    sum += future.get();
}
return sum;
```

- `future.get()` **bloqueia** a thread que chamou `processAll` até aquela tarefa terminar e então devolve o resultado.
- Os resultados são coletados na ordem da lista. Isso não atrasa nada: enquanto se espera o primeiro, os outros continuam rodando. O tempo total é o da tarefa mais lenta de cada rodada, não a soma de todas.

**Por que a soma não precisa de sincronização (e o J04 precisou):**
a variável `sum` é **local** e só a thread que chamou `processAll` mexe nela. As threads do pool não tocam em `sum`; elas apenas devolvem valores pelos seus `Future`. Sem estado compartilhado, não há *race condition*.

O `Future` também garante visibilidade: o modelo de memória do Java dá uma garantia de happens-before entre o fim da tarefa e o retorno de `get()`. Então o resultado lido está sempre completo e atualizado.

Esse é o ponto de design principal: **em vez de várias threads escreverem num acumulador compartilhado, cada uma devolve seu resultado e uma única thread soma tudo.**

## 4. Tratamento de erros

### 4.1 Falha no worker: `ExecutionException`

```java
} catch (ExecutionException e) {
    cancelAll(futures);
    throw new TaskProcessingException("Falha ao processar tarefa", e.getCause());
}
```

Quando o worker lança uma exceção dentro da thread do pool, ela não se perde. O pool guarda a exceção no `Future`, e o `get()` a relança **embrulhada** numa `ExecutionException`:

```
worker lança IllegalStateException("boom")
        ↓  (guardada no Future)
future.get() lança ExecutionException
                    └── getCause() = IllegalStateException("boom")
```

Por isso o código usa `e.getCause()` e não `e`. O critério pede **a causa original**, e o teste confere que é **exatamente o mesmo objeto**:

```java
.cause().isSameAs(boom);
```

Se o código passasse `e`, a causa seria a `ExecutionException`, e o teste falharia.

### 4.2 Cancelando as outras tarefas

```java
private static void cancelAll(List<Future<Integer>> futures) {
    for (Future<Integer> future : futures) {
        future.cancel(true);
    }
}
```

Se uma tarefa falhou, o resultado final já está perdido e continuar processando as outras só desperdiça recursos. O `cancel(true)` age de forma diferente conforme o estado da tarefa:

| Estado da tarefa | Efeito de `cancel(true)` |
|---|---|
| Ainda na fila | Sai da fila e nunca roda |
| Rodando | A thread recebe uma **interrupção** (`true` = "pode interromper") |
| Já terminou | Nada acontece |

A interrupção é **cooperativa**: ela não mata a thread. Ela só liga uma flag e faz métodos como `Thread.sleep` lançarem `InterruptedException`. Se o worker ignorar a interrupção, ele vai rodar até o fim.

### 4.3 Interrupção de quem chamou: `InterruptedException`

```java
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    cancelAll(futures);
    throw new TaskProcessingException("Processamento interrompido", e);
}
```

O `future.get()` pode lançar `InterruptedException` se **a thread que chamou `processAll`** for interrompida enquanto espera, por exemplo porque alguém pediu para a aplicação encerrar.

O `Thread.currentThread().interrupt()` é a parte importante. Quando a `InterruptedException` é lançada, a flag de interrupção da thread **é limpa**. Se o código apenas capturasse a exceção, o pedido de "pare" sumiria e quem está mais acima nunca saberia. Religar a flag preserva esse aviso. **Nunca engula `InterruptedException` em silêncio.**

Por que lançar `TaskProcessingException` e não deixar a `InterruptedException` sair? Porque a assinatura do método não declara `throws InterruptedException`, que é uma exceção *checked*. A `TaskProcessingException` é uma `RuntimeException` e não exige declaração.

## 5. Encerramento: `shutdown()` no `finally`

```java
} finally {
    executor.shutdown();
}
```

**Por que é obrigatório:** as threads de um pool fixo **não são daemon** e ficam vivas esperando novas tarefas para sempre. Sem `shutdown()`, cada chamada a `processAll` deixaria 4 threads paradas na memória. Elas se acumulam e podem impedir a JVM de terminar.

**Por que no `finally`:** ele roda em qualquer caso, com sucesso, com exceção ou com `return`. O `executor.shutdown()` roda até no caminho do `return sum`.

**`shutdown()` versus `shutdownNow()` versus `awaitTermination()`:**

| Método | O que faz |
|---|---|
| `shutdown()` | Não aceita tarefas novas e deixa as que já estão na fila terminarem. **Não espera** por elas. |
| `shutdownNow()` | Não aceita tarefas novas, **descarta a fila** e interrompe as threads em execução. |
| `awaitTermination(t)` | **Espera** até `t` pelo término das threads. |

Neste código o `shutdown()` basta:
- **No sucesso**, todas as tarefas já terminaram, pois o `get()` esperou cada uma. As threads encerram logo em seguida.
- **Na falha**, o `cancelAll` já tirou as tarefas da fila e interrompeu as que estavam rodando. O `shutdown()` impede tarefas novas, e as threads morrem quando as tarefas canceladas terminam.

## 6. A conta do tempo

Com 20 tarefas de 100 ms e 4 threads:

```
Rodada 1: task-0..3    ████  100 ms
Rodada 2: task-4..7    ████  100 ms
Rodada 3: task-8..11   ████  100 ms
Rodada 4: task-12..15  ████  100 ms
Rodada 5: task-16..19  ████  100 ms
                       ─────────────
                       ≈ 500 ms  (limite do teste: 1 s)
```

O caso geral é `teto(tarefas / threads) × tempo por tarefa`. Na prática, uma thread já pega a próxima tarefa assim que fica livre, e as rodadas se sobrepõem um pouco.

## 7. O `TaskProcessingException`

```java
public class TaskProcessingException extends RuntimeException {
    public TaskProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

- **Unchecked** (`RuntimeException`): quem chama não é obrigado a usar `try/catch`.
- **Encadeamento de exceções** (`cause`): a exceção original fica guardada, com todo o stack trace, e aparece como `Caused by:` no log. Lançar uma exceção nova sem a causa apagaria a informação de onde o erro aconteceu de fato.

## 8. Como o teste comprova cada critério

### `TrackingWorker`: medindo a concorrência máxima

```java
public Integer apply(String task) {
    int now = current.incrementAndGet();      // entrei: +1 rodando
    max.accumulateAndGet(now, Math::max);     // guarda o maior valor já visto
    try {
        Thread.sleep(sleepMillis);            // simula trabalho lento
    } finally {
        current.decrementAndGet();            // saí: -1 rodando
    }
    return task.length();
}
```

- `current` conta quantos workers estão rodando **neste momento**.
- `max.accumulateAndGet(now, Math::max)` atualiza o máximo de forma atômica, sem lock. Ele usa a mesma técnica de CAS do `AtomicCounter` do J04.
- É o J04 aplicado: os contadores são acessados por várias threads, então precisam ser atômicos.

O teste `J05_neverRunsMoreThanFourAtOnce` exige `max` entre 1 e 4.

### `assertTimeoutPreemptively`: o limite de 1 s

```java
int sum = assertTimeoutPreemptively(Duration.ofSeconds(1),
        () -> J05ParallelProcessor.processAll(tasks(20), worker));
```

A palavra *preemptively* significa que o teste **aborta** a execução quando passa de 1 s, em vez de esperar terminar e só então reclamar. Uma implementação sequencial, de 2 s, falha aqui. Uma sem limite de threads também falha, mas pelo outro critério: `max ≤ 4`.

### Falha com causa original

O worker lança `boom` na `task-3`, e o teste confere que a causa é **o mesmo objeto**, com `isSameAs` e não `isEqualTo`.

### Nenhuma thread vazada

```java
Set<Thread> before = liveThreads();
J05ParallelProcessor.processAll(...);
assertNoLeakedThreads(before);
```

1. Tira uma foto de todas as threads vivas antes da chamada.
2. Depois da chamada, procura threads novas que continuam vivas, ignorando as do `ForkJoinPool.commonPool`, que são da JVM.
3. Espera até 2 s, porque depois do `shutdown()` as threads levam alguns milissegundos para morrer.

O teste roda tanto no sucesso quanto na falha, e isso prova que o `shutdown()` está no `finally`. Sem `shutdown()`, as 4 threads do pool ficariam vivas e o teste falharia.

## 9. Limitações e alternativas

### Limitações desta implementação

- **Detecção de falha em ordem.** Se a `task-0` demora 5 s e a `task-3` falha em 10 ms, o `get()` ainda espera os 5 s da `task-0` antes de chegar na `task-3`. Para detectar a primeira falha assim que ela ocorre, use `ExecutorCompletionService`, que entrega os resultados **na ordem em que terminam**:
  ```java
  CompletionService<Integer> cs = new ExecutorCompletionService<>(executor);
  for (String t : tasks) cs.submit(() -> worker.apply(t));
  for (int i = 0; i < tasks.size(); i++) sum += cs.take().get();
  ```
- **Worker que devolve `null`.** O `sum += future.get()` faria o desembrulhamento (*unboxing*) de `null` e lançaria `NullPointerException` na thread que chamou, sem passar pela `TaskProcessingException`. O enunciado não cobre esse caso.
- **Overflow.** A soma é `int`, como exige a assinatura. Com resultados muito grandes, o valor passaria do limite. Usar `Math.addExact` faria o erro aparecer em vez de dar um número errado.

### Outras formas de resolver

| Abordagem | Comentário |
|---|---|
| `executor.invokeAll(callables)` | Envia tudo e espera tudo numa chamada só. Mais curto, mas espera **todas** as tarefas mesmo que uma falhe logo no começo. |
| `Semaphore(4)` + threads próprias | Também limita a concorrência, mas o código precisa gerenciar as threads por conta própria. É mais código e mais chance de erro. |
| `CompletableFuture.supplyAsync(..., executor)` | Estilo mais funcional, com `thenApply` e `allOf`. Também precisa do pool de 4 threads e também precisa de `shutdown`. |
| `parallelStream()` | **Não serve.** Usa o `ForkJoinPool.commonPool`, compartilhado com a JVM inteira, sem um limite de 4 confiável. Para tarefas bloqueantes, como I/O ou `sleep`, ele ocupa threads que o resto da aplicação usa (é a pergunta 4 do J06). |
| `try (ExecutorService ex = ...)` | No **Java 19+**, o `ExecutorService` é `AutoCloseable`, e o `close()` faz `shutdown` e espera o término. **Não existe no Java 8**, por isso usei `finally`. |

## 10. Resumo para entrevista

> "Uso um `newFixedThreadPool(4)`: o pool tem só 4 threads, então o limite é garantido pela estrutura, e o excedente espera na fila. Envio cada tarefa com `submit`, guardo os `Future` e somo com `get()` numa variável local, só na thread que chamou, sem estado compartilhado e sem sincronização. Uma exceção do worker chega embrulhada em `ExecutionException`; repasso o `getCause()` dentro da `TaskProcessingException` e cancelo as tarefas restantes. Se quem chamou for interrompido, religo a flag de interrupção. E o `shutdown()` fica no `finally`, porque as threads do pool não são daemon e vazariam. 20 tarefas de 100 ms com 4 threads dão 5 rodadas, cerca de 500 ms."
