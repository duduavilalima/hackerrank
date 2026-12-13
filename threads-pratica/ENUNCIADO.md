# Prática HackerRank — Java Core: Threads

Oito questões em quatro níveis. Cada uma tem um stub em
`backend/src/main/java/com/example/threadspratica/<nível>/` que lança
`UnsupportedOperationException("TODO: <ID>")` e testes que começam vermelhos. Os testes
**visíveis** são os casos do enunciado; os **ocultos** cobrem bordas, volume e condições de corrida.

O gabarito de cada questão fica fechado num bloco "Gabarito": abra só depois de implementar.

- [Básico](#básico): [B01](#b01--soma-paralela-thread-e-join) · [B02](#b02--conta-bancária-thread-safe-synchronized)
- [Iniciante](#iniciante): [I01](#i01--tarefas-em-pool-com-resultados-em-ordem-executorservice-e-future) · [I02](#i02--produtorconsumidor-blockingqueue)
- [Intermediário](#intermediário): [M01](#m01--limitador-de-concorrência-semaphore) · [M02](#m02--memoizer-concorrente-concurrenthashmap-e-futuretask)
- [Avançado](#avançado): [A01](#a01--transferências-sem-deadlock-ordem-de-locks) · [A02](#a02--relatório-assíncrono-completablefuture)
- [Perguntas conceituais](#perguntas-conceituais)

---

## Básico

#### B01 — Soma paralela (Thread e join)
Some os elementos de um `int[]` dividindo o array em `threads` fatias. Cada fatia é somada por
uma `Thread` criada por você (`new Thread(...)`); a thread chamadora espera todas com `join()` e
combina os resultados parciais.

Assinatura (`basico.B01ParallelSum`):
```java
public static long parallelSum(int[] values, int threads)
```
Critérios de aceite:
- Array vazio retorna `0`.
- `threads` maior que o tamanho do array é permitido.
- `threads <= 0` ou `values == null` lançam `IllegalArgumentException`.
- O resultado é `long`: a soma não pode estourar `int`.
- 10⁷ elementos em menos de 2 s.

<details><summary>Gabarito</summary>

```java
if (values == null || threads <= 0) throw new IllegalArgumentException();
long[] partial = new long[threads];          // cada thread escreve só no seu índice
Thread[] workers = new Thread[threads];
int chunk = (values.length + threads - 1) / threads;
for (int t = 0; t < threads; t++) {
    int from = Math.min(values.length, t * chunk), to = Math.min(values.length, from + chunk), idx = t;
    workers[t] = new Thread(() -> {
        long sum = 0;
        for (int i = from; i < to; i++) sum += values[i];
        partial[idx] = sum;
    });
    workers[t].start();
}
long total = 0;
for (int t = 0; t < threads; t++) {
    try { workers[t].join(); }        // join cria happens-before: partial[t] fica visível
    catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IllegalStateException(e); }
    total += partial[t];
}
return total;
```
</details>

#### B02 — Conta bancária thread-safe (synchronized)
Conta com saldo em centavos (`long`) usada por várias threads ao mesmo tempo.

Contrato (`basico.B02SafeBankAccount`):
```java
public B02SafeBankAccount(long initialBalance)
public void deposit(long amount)
public boolean withdraw(long amount)
public long balance()
```
Critérios de aceite:
- Saldo inicial negativo lança `IllegalArgumentException`.
- `deposit`/`withdraw` com valor `<= 0` lançam `IllegalArgumentException`.
- `withdraw` sem saldo suficiente retorna `false` e não altera o saldo.
- Com 8 threads depositando ao mesmo tempo, nenhum depósito se perde.
- Com 100 threads sacando de um saldo que só cobre 50 saques, exatamente 50 são aceitos e o saldo
  nunca fica negativo.

<details><summary>Gabarito</summary>

```java
private long balance;

public B02SafeBankAccount(long initialBalance) {
    if (initialBalance < 0) throw new IllegalArgumentException();
    this.balance = initialBalance;
}

public synchronized void deposit(long amount) {
    if (amount <= 0) throw new IllegalArgumentException();
    balance += amount;                       // ler-somar-escrever: precisa do lock
}

public synchronized boolean withdraw(long amount) {
    if (amount <= 0) throw new IllegalArgumentException();
    if (balance < amount) return false;      // verificar e agir no MESMO bloco sincronizado
    balance -= amount;
    return true;
}

public synchronized long balance() { return balance; }   // synchronized também na leitura (visibilidade)
```
</details>

---

## Iniciante

#### I01 — Tarefas em pool com resultados em ordem (ExecutorService e Future)
Execute uma lista de `Callable` num pool de `poolSize` threads e devolva os resultados **na ordem
da lista de entrada**, independentemente da ordem em que terminarem.

Assinatura (`iniciante.I01TaskRunner`):
```java
public static <T> List<T> runAll(List<Callable<T>> tasks, int poolSize)
```
Critérios de aceite:
- Resultados na ordem de entrada.
- No máximo `poolSize` tarefas rodando ao mesmo tempo, e elas de fato rodam em paralelo
  (10 tarefas de 100 ms com 5 threads terminam bem antes de 1 s).
- Se uma tarefa falhar, lança `TaskFailedException` (já fornecida) com a exceção **original** como
  causa, e não a `ExecutionException`.
- O executor é encerrado ao final, com sucesso ou falha: nenhuma thread fica viva.
- Lista vazia retorna lista vazia; `poolSize <= 0` lança `IllegalArgumentException`.

<details><summary>Gabarito</summary>

```java
if (poolSize <= 0) throw new IllegalArgumentException();
ExecutorService executor = Executors.newFixedThreadPool(poolSize);
try {
    List<Future<T>> futures = new ArrayList<>();
    for (Callable<T> task : tasks) futures.add(executor.submit(task));   // submete tudo antes de esperar
    List<T> results = new ArrayList<>();
    for (Future<T> f : futures) {                                         // espera na ordem de entrada
        try { results.add(f.get()); }
        catch (ExecutionException e) { throw new TaskFailedException("tarefa falhou", e.getCause()); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new TaskFailedException("interrompido", e); }
    }
    return results;
} finally {
    executor.shutdownNow();                                               // também no caminho de erro
}
```
</details>

#### I02 — Produtor/consumidor (BlockingQueue)
Conte as palavras de várias listas usando o padrão produtor/consumidor:
- uma thread **produtora** por lista de `producers`, publicando cada palavra numa `BlockingQueue`
  limitada a `QUEUE_CAPACITY = 10`;
- `consumers` threads **consumidoras** que retiram as palavras e contam as ocorrências;
- quando todos os produtores terminam, os consumidores são encerrados com uma *poison pill*.

Assinatura (`iniciante.I02WordCounter`):
```java
public static Map<String, Integer> countWords(List<List<String>> producers, int consumers)
```
Critérios de aceite:
- Retorna palavra → número de ocorrências, exato mesmo com muitos produtores e consumidores.
- Qualquer string é palavra válida, inclusive `""`, `"END"` e `"POISON"`: a pill não pode ser
  confundida com dados.
- Nunca trava: mais consumidores que palavras, muitos produtores com a fila pequena etc.
- Nenhuma thread fica viva ao retornar.
- `consumers <= 0` lança `IllegalArgumentException`.

<details><summary>Gabarito</summary>

```java
if (consumers <= 0) throw new IllegalArgumentException();
BlockingQueue<String> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
String pill = new String("POISON");          // objeto único: compare com ==, nunca com equals
Map<String, Integer> counts = new ConcurrentHashMap<>();

List<Thread> producerThreads = producers.stream().map(words -> new Thread(() -> {
    try { for (String w : words) queue.put(w); }               // put bloqueia com a fila cheia
    catch (InterruptedException e) { Thread.currentThread().interrupt(); }
})).toList();
List<Thread> consumerThreads = IntStream.range(0, consumers).mapToObj(i -> new Thread(() -> {
    try {
        while (true) {
            String w = queue.take();
            if (w == pill) return;
            counts.merge(w, 1, Integer::sum);                   // merge é atômico no ConcurrentHashMap
        }
    } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
})).toList();

consumerThreads.forEach(Thread::start);
producerThreads.forEach(Thread::start);
try {
    for (Thread t : producerThreads) t.join();                  // 1) produtores terminam
    for (int i = 0; i < consumers; i++) queue.put(pill);        // 2) uma pill por consumidor
    for (Thread t : consumerThreads) t.join();                  // 3) consumidores terminam
} catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IllegalStateException(e); }
return new HashMap<>(counts);
```
</details>

---

## Intermediário

#### M01 — Limitador de concorrência (Semaphore)
Garanta que no máximo `maxConcurrent` tarefas executem ao mesmo tempo através de `execute`; as
demais chamadas bloqueiam até haver vaga.

Contrato (`intermediario.M01ConcurrencyLimiter`):
```java
public M01ConcurrencyLimiter(int maxConcurrent)
public <T> T execute(Callable<T> task) throws Exception
public int available()      // vagas livres neste momento
```
Critérios de aceite:
- `maxConcurrent <= 0` lança `IllegalArgumentException`.
- `execute` devolve o resultado da tarefa ou relança a **mesma** exceção que ela lançou.
- Nunca mais que `maxConcurrent` execuções simultâneas, mas até esse limite elas rodam em paralelo.
- A vaga sempre volta, inclusive quando a tarefa falha: depois de 100 falhas, `available()` ainda
  é igual a `maxConcurrent`.
- Thread interrompida enquanto espera vaga recebe `InterruptedException`, e o limitador continua
  com o número certo de vagas (nem uma a mais, nem uma a menos).

<details><summary>Gabarito</summary>

```java
private final Semaphore permits;

public M01ConcurrencyLimiter(int maxConcurrent) {
    if (maxConcurrent <= 0) throw new IllegalArgumentException();
    permits = new Semaphore(maxConcurrent);
}

public <T> T execute(Callable<T> task) throws Exception {
    permits.acquire();          // FORA do try: se for interrompida aqui, não adquiriu e não deve devolver
    try {
        return task.call();
    } finally {
        permits.release();
    }
}

public int available() { return permits.availablePermits(); }
```
</details>

#### M02 — Memoizer concorrente (ConcurrentHashMap e FutureTask)
Cache de uma função cara, seguro para várias threads.

Contrato (`intermediario.M02Memoizer<K, V>`):
```java
public M02Memoizer(Function<K, V> compute)
public V get(K key)
public int size()           // só resultados calculados com sucesso
```
Critérios de aceite:
- Cada chave é calculada **uma única vez**, mesmo com 16 threads pedindo a mesma chave ao mesmo
  tempo; todas recebem o mesmo objeto.
- Chaves diferentes são calculadas em paralelo: nada de lock global em volta do cálculo
  (4 chaves de 200 ms terminam bem antes de 800 ms).
- Se `compute` lançar uma `RuntimeException`, ela é relançada como está e **não** fica em cache:
  a próxima chamada calcula de novo.
- 4 threads × 100 mil leituras de 1.000 chaves em menos de 1 s, com exatamente 1.000 cálculos.
- Chave `null` lança `IllegalArgumentException`.

<details><summary>Gabarito</summary>

```java
private final Function<K, V> compute;
private final ConcurrentHashMap<K, FutureTask<V>> cache = new ConcurrentHashMap<>();

public V get(K key) {
    if (key == null) throw new IllegalArgumentException();
    FutureTask<V> future = cache.get(key);
    if (future == null) {
        FutureTask<V> created = new FutureTask<>(() -> compute.apply(key));
        future = cache.putIfAbsent(key, created);   // só uma thread vence a corrida por chave
        if (future == null) {
            future = created;
            created.run();                           // calcula fora de lock; as outras esperam no get()
        }
    }
    try {
        return future.get();
    } catch (ExecutionException e) {
        cache.remove(key, future);                   // falha não fica em cache
        if (e.getCause() instanceof RuntimeException re) throw re;
        if (e.getCause() instanceof Error err) throw err;
        throw new IllegalStateException(e.getCause());
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new IllegalStateException(e);
    }
}

public int size() {
    return (int) cache.values().stream().filter(f -> {
        if (!f.isDone()) return false;
        try { f.get(); return true; } catch (Exception e) { return false; }
    }).count();
}
```

`cache.computeIfAbsent(key, compute)` também passa nos testes, mas segura o lock interno do mapa
durante o cálculo: chaves que caem no mesmo *bin* esperam umas pelas outras, e `compute` não pode
acessar o próprio cache (recursão lança `IllegalStateException`).
</details>

---

## Avançado

#### A01 — Transferências sem deadlock (ordem de locks)
Banco com contas indexadas de `0` a `n-1`, usado por muitas threads.

Contrato (`avancado.A01Bank`):
```java
public A01Bank(long[] initialBalances)
public boolean transfer(int from, int to, long amount)
public long balance(int account)
public long totalBalance()  // só precisa ser exato sem transferências em andamento
```
Critérios de aceite:
- `transfer` é atômica: debita e credita juntas, ou nada acontece. Sem saldo suficiente retorna
  `false`.
- Conta inexistente, `from == to`, `amount <= 0` ou saldo inicial negativo lançam
  `IllegalArgumentException`.
- **Nunca entra em deadlock**, mesmo com 200 mil transferências cruzadas (0→1 e 1→0 ao mesmo tempo).
- O total do banco se conserva e nenhum saldo fica negativo sob 8 threads fazendo transferências
  aleatórias.
- Um lock por conta: transferências entre contas distintas não esperam umas pelas outras
  (critério de design, discutido nas perguntas conceituais, sem teste automático).

<details><summary>Gabarito</summary>

```java
private final long[] balances;
private final Object[] locks;               // um lock por conta

public A01Bank(long[] initialBalances) {
    for (long b : initialBalances) if (b < 0) throw new IllegalArgumentException();
    balances = initialBalances.clone();
    locks = new Object[balances.length];
    for (int i = 0; i < locks.length; i++) locks[i] = new Object();
}

public boolean transfer(int from, int to, long amount) {
    check(from); check(to);
    if (from == to || amount <= 0) throw new IllegalArgumentException();
    // Ordem global de aquisição (menor índice primeiro) elimina a espera circular
    Object first = locks[Math.min(from, to)], second = locks[Math.max(from, to)];
    synchronized (first) {
        synchronized (second) {
            if (balances[from] < amount) return false;
            balances[from] -= amount;
            balances[to] += amount;
            return true;
        }
    }
}

public long balance(int account) {
    check(account);
    synchronized (locks[account]) { return balances[account]; }
}

public long totalBalance() {
    long total = 0;
    for (int i = 0; i < balances.length; i++) total += balance(i);
    return total;
}

private void check(int account) {
    if (account < 0 || account >= balances.length) throw new IllegalArgumentException();
}
```

Alternativa: `ReentrantLock` por conta com `tryLock(timeout)` e nova tentativa, que evita o
deadlock sem impor ordem, à custa de mais código.
</details>

#### A02 — Relatório assíncrono (CompletableFuture)
Monte o relatório de um usuário combinando duas chamadas remotas **bloqueantes**. `User`, `Order`,
`Report`, `UserClient` e `OrderClient` já estão prontos em `avancado.A02Clients`.

Assinatura (`avancado.A02ReportService`):
```java
public static CompletableFuture<Report> buildReport(long userId, UserClient users, OrderClient orders,
        Executor executor)
```
Critérios de aceite:
- Retorna imediatamente (menos de 100 ms, mesmo com clientes que levam 300 ms).
- As chamadas rodam no `executor` recebido, nunca na thread chamadora nem no `commonPool`.
- `users` e `orders` são chamados **em paralelo** (duas chamadas de 300 ms terminam em menos de 520 ms).
- Se `orders` falhar ou demorar mais que `ORDERS_TIMEOUT_MS` (500 ms), o relatório sai com 0
  pedidos e total zero.
- Se `users` falhar, o future completa com erro e `get()` lança `ExecutionException` cuja causa é
  a exceção **original**.
- `total` é a soma dos totais dos pedidos (`BigDecimal`).

<details><summary>Gabarito</summary>

```java
CompletableFuture<User> user = CompletableFuture.supplyAsync(() -> users.fetch(userId), executor);
CompletableFuture<List<Order>> userOrders = CompletableFuture
        .supplyAsync(() -> orders.fetch(userId), executor)
        .completeOnTimeout(List.of(), ORDERS_TIMEOUT_MS, TimeUnit.MILLISECONDS)   // demorou: lista vazia
        .exceptionally(e -> List.of());                                          // falhou: lista vazia
return user.thenCombine(userOrders, (u, list) -> new Report(
        u.name(),
        list.size(),
        list.stream().map(Order::total).reduce(BigDecimal.ZERO, BigDecimal::add)));
```

A falha de `users` não é tratada de propósito: ela se propaga pelo `thenCombine` dentro de uma
`CompletionException`, e `get()` a desembrulha, entregando a exceção original como causa da
`ExecutionException`.
</details>

---

## Perguntas conceituais

Sem testes: responda por escrito, em voz alta ou num arquivo seu.

1. **B01** — Por que `partial[idx]` não precisa ser `volatile` nem `AtomicLongArray`? O que
   garante que a thread principal enxerga o valor escrito pela worker?
2. **B02** — Se só `deposit` e `withdraw` fossem `synchronized` e `balance()` não, que problema
   poderia aparecer? E com `volatile long balance` sem nenhum `synchronized`?
3. **I01** — Qual a diferença entre `shutdown()` e `shutdownNow()`? Por que o `finally` importa
   aqui? O que `invokeAll` mudaria na sua solução?
4. **I02** — Por que uma pill por consumidor? O que acontece se os produtores ainda estiverem
   rodando quando você enfileira as pills?
5. **M01** — Por que o `acquire()` fica fora do `try`? O que muda com `Semaphore(n, true)` (justo)?
6. **M02** — Compare `computeIfAbsent` com `putIfAbsent` + `FutureTask`. Quando o primeiro vira
   gargalo ou falha?
7. **A01** — Liste as quatro condições de Coffman e diga qual delas a ordenação de locks quebra.
   Por que um único `synchronized` no banco inteiro também evita deadlock, e qual o custo?
8. **A02** — `thenApply` × `thenApplyAsync` × `thenCompose`: em qual thread cada um roda? Por que
   não usar o `commonPool` para chamadas bloqueantes?
