# J04: contador thread-safe

Classes desta pasta: `Counter`, `UnsafeCounter`, `SafeCounter`, `SynchronizedCounter`, `AtomicCounter`.
Teste: `backend/src/test/java/com/example/hackerrank/practice/core/J04CounterTest.java`.
Enunciado: [`docs/hackerrank-pratica.md`](../../../../../../../../../docs/hackerrank-pratica.md#j04--contador-thread-safe-concorrência--10-min).

## 1. Por que o `UnsafeCounter` falha

```java
public void increment() {
    count++;
}
```

`count++` parece uma operação só, mas a JVM executa três passos:

1. **lê** o valor de `count` da memória;
2. **soma** 1 a esse valor;
3. **grava** o resultado de volta em `count`.

Entre esses passos outra thread pode entrar. Com `count = 5` e duas threads, pode acontecer isto:

| Tempo | Thread A | Thread B | `count` |
|---|---|---|---|
| t1 | lê 5 | | 5 |
| t2 | | lê 5 | 5 |
| t3 | soma → 6 | | 5 |
| t4 | | soma → 6 | 5 |
| t5 | grava 6 | | 6 |
| t6 | | grava 6 | **6** |

Houve dois incrementos, mas o valor final é 6, não 7. Um incremento se perdeu. Esse problema se chama **lost update**, um tipo de *race condition*.

Existe ainda um segundo problema, a **visibilidade**. Pelo modelo de memória do Java, uma thread pode trabalhar com uma cópia do valor guardada no cache do processador. Sem uma sincronização que force a troca de dados entre as threads, nada garante que uma thread veja o que a outra gravou.

Um contador thread-safe precisa resolver as duas coisas:
- **Atomicidade**: ler, somar e gravar acontecem como um passo indivisível.
- **Visibilidade**: o valor gravado por uma thread fica visível para as outras.

## 2. `SafeCounter`: `synchronized` no método

```java
public class SafeCounter implements Counter {

    private int count;

    @Override
    public synchronized void increment() {
        count++;
    }

    @Override
    public synchronized int get() {
        return count;
    }
}
```

### O que `synchronized` faz

Todo objeto Java tem um **monitor**, que funciona como um cadeado interno. Um método de instância marcado como `synchronized` usa o monitor do próprio objeto (`this`):

- **Ao entrar** no método, a thread precisa pegar o monitor. Se outra thread estiver com ele, ela espera.
- **Ao sair**, normalmente ou por exceção, a thread devolve o monitor.

Isso dá as duas garantias:

1. **Exclusão mútua (atomicidade)**: só uma thread por vez executa `count++` naquele objeto. Os três passos não se misturam mais.
2. **Visibilidade (happens-before)**: pelo modelo de memória do Java, tudo o que uma thread fez antes de devolver um monitor fica visível para a próxima thread que pegar o mesmo monitor.

### Por que o `get()` também é `synchronized`

Esse detalhe costuma aparecer em entrevista. Se só o `increment()` fosse sincronizado:

```java
public int get() { return count; }   // sem synchronized
```

o `get()` não pegaria o monitor, e então não haveria a garantia de happens-before entre o último `increment()` e essa leitura. A thread que chama `get()` poderia ver um valor antigo. A leitura de um `int` em si é atômica; o que falta é a **visibilidade**.

Leitura e escrita precisam usar **o mesmo lock**.

### Propriedades do `synchronized`

- **Reentrante**: a thread que já tem o monitor pode entrar de novo em outro método `synchronized` do mesmo objeto sem travar em si mesma.
- **Por instância**: dois objetos `SafeCounter` diferentes não disputam o mesmo lock.
- **Bloqueante**: quem não consegue o lock fica parado esperando. Com muita disputa entre threads, isso custa desempenho.

## 3. `SynchronizedCounter`: `synchronized` com lock privado

```java
public class SynchronizedCounter implements Counter {

    private final Object lock = new Object();
    private int count;

    @Override
    public void increment() {
        synchronized (lock) {
            count++;
        }
    }

    @Override
    public int get() {
        synchronized (lock) {
            return count;
        }
    }
}
```

Funciona igual ao `SafeCounter`, com uma diferença: **em qual objeto se trava**.

### Por que não travar no `this`

No `SafeCounter` o lock é o próprio objeto, e qualquer código externo que tenha uma referência a ele também pode travá-lo:

```java
SafeCounter c = new SafeCounter();
synchronized (c) {          // código de fora pega o MESMO monitor
    Thread.sleep(60_000);   // nenhuma outra thread consegue incrementar por 1 minuto
}
```

Isso pode travar o contador por tempo indefinido ou causar deadlock, e o problema estaria fora da classe, difícil de achar.

Com `private final Object lock`:
- **`private`**: só a própria classe enxerga o lock, então ninguém de fora interfere nele.
- **`final`**: a referência não muda. Se o lock fosse trocado por outro objeto, threads diferentes poderiam travar objetos diferentes e a exclusão mútua deixaria de existir.

Essa é uma recomendação conhecida, presente no *Effective Java* e nas regras de código seguro da CERT. O `synchronized (lock)` em bloco também deixa a região travada do tamanho exato que precisa.

## 4. `AtomicCounter`: `AtomicInteger`, sem bloqueio

```java
public class AtomicCounter implements Counter {

    private final AtomicInteger count = new AtomicInteger();

    @Override
    public void increment() {
        count.incrementAndGet();
    }

    @Override
    public int get() {
        return count.get();
    }
}
```

### Como funciona: CAS (Compare-And-Swap)

O `AtomicInteger` não usa lock. Ele usa uma instrução do processador chamada **CAS** (no x86, `LOCK CMPXCHG`), que faz o seguinte em um único passo indivisível:

> "Se o valor na memória ainda for **X**, troque por **Y** e me diga que deu certo. Se não for, não mude nada e me diga que falhou."

Em pseudocódigo, o `incrementAndGet()` faz:

```java
int atual, novo;
do {
    atual = valor;          // lê
    novo  = atual + 1;      // soma
} while (!CAS(valor, atual, novo));   // grava só se ninguém mudou no meio
return novo;
```

Voltando ao caso das duas threads com `count = 5`:
- A e B leem 5.
- A faz `CAS(5 → 6)` e consegue.
- B tenta `CAS(5 → 6)` e **falha**, porque o valor agora é 6. B lê de novo (6), calcula 7 e tenta `CAS(6 → 7)`, que funciona.
- Resultado: 7. Nenhum incremento se perde.

### Visibilidade

O valor interno do `AtomicInteger` é `volatile`. Por isso `get()` sempre devolve o valor mais recente e não precisa de lock.

### Por que `final`

Pelo mesmo motivo do lock privado: o contador nunca deve ser trocado por outro objeto. Além disso, um campo `final` fica visível corretamente para todas as threads assim que o construtor termina.

### Vantagens e limites

- **Lock-free**: nenhuma thread fica parada esperando. Quem falha no CAS apenas tenta de novo.
- Costuma ser **mais rápido** que `synchronized` para operações simples, como incrementar um número.
- Com **muita disputa**, muitas threads ficam repetindo o CAS e desperdiçam CPU. Para esse cenário o Java 8 trouxe o `LongAdder`, que espalha a soma em várias células e só junta tudo no `sum()`.
- Só serve para operações sobre **uma única variável**. Se for preciso atualizar duas variáveis juntas de forma consistente, volta-se ao lock.

## 5. Por que `volatile int count` não resolveria

```java
private volatile int count;
public void increment() { count++; }   // continua QUEBRADO
```

`volatile` garante **visibilidade**: toda leitura vê a última escrita. Ele **não garante atomicidade**, então o `count++` continua sendo três passos separados e a tabela da seção 1 continua acontecendo. Essa é uma pergunta comum de entrevista, e aparece também no J06.

## 6. Comparação

| | `UnsafeCounter` | `SafeCounter` | `SynchronizedCounter` | `AtomicCounter` |
|---|---|---|---|---|
| Atomicidade | ❌ | ✅ monitor | ✅ monitor | ✅ CAS |
| Visibilidade | ❌ | ✅ | ✅ | ✅ `volatile` interno |
| Lock | — | `this` (público) | objeto privado | nenhum |
| Bloqueia threads | — | sim | sim | não |
| Código externo pode interferir | — | sim | não | não |

**Quando usar cada uma:**
- Contador ou flag simples → `AtomicInteger`/`AtomicLong`. Com muita disputa → `LongAdder`.
- Várias variáveis que precisam mudar juntas → `synchronized` com lock privado, ou `ReentrantLock`.

## 7. Como o teste comprova

```java
static int hammer(Counter counter) throws InterruptedException {
    CountDownLatch start = new CountDownLatch(1);
    // cria 8 threads; cada uma espera em start.await()
    // e depois faz 10.000 increment()
    start.countDown();          // libera todas ao mesmo tempo
    for (Thread t : threads) t.join();
    return counter.get();
}
```

- **`CountDownLatch` como largada**: sem ele, a primeira thread poderia terminar seus 10.000 incrementos antes de a última começar, e quase não haveria disputa. Com todas esperando no `await()` e soltas juntas pelo `countDown()`, a disputa é máxima e o teste fica rigoroso.
- **`join()`**: espera cada thread terminar. Também cria uma garantia de happens-before, então a thread principal vê tudo o que as threads fizeram antes de chamar `get()`.
- **`@RepeatedTest(20)`**: erros de concorrência dependem da ordem em que o sistema executa as threads, então uma execução que passa não prova nada. Repetir 20 vezes, como pede o critério de aceite, aumenta muito a chance de um bug aparecer.
- **O teste do `UnsafeCounter` com `@Disabled`**: ele *pode* passar ou falhar dependendo da execução. Um teste instável quebraria o build aleatoriamente, por isso fica desativado. A anotação e o texto explicativo servem de documentação. Habilitando o teste, em geral o resultado fica bem abaixo de 80000.

## Resumo para entrevista

> "`count++` é ler-somar-gravar, não é atômico, e por isso incrementos se perdem. Há duas soluções. Com `synchronized`, a exclusão mútua garante atomicidade e o happens-before garante visibilidade; o `get()` também precisa ser sincronizado, e é melhor travar num objeto privado do que no `this`. Com `AtomicInteger`, o CAS faz o incremento sem lock e o `volatile` interno cuida da visibilidade. `volatile` sozinho não basta, porque garante visibilidade mas não atomicidade."
